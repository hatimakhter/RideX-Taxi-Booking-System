package com.akhterhunt.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.json.JSONObject;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.akhterhunt.dto.PaymentOrderDTO;
import com.akhterhunt.dto.PaymentVerificationDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Payment;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.PaymentMethod;
import com.akhterhunt.enums.PaymentStatus;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.BookingRepository;
import com.akhterhunt.repository.PaymentRepository;
import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.PaymentService;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger =
            LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final RazorpayClient razorpayClient;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;


    /* =====================================
       GET USER
    ===================================== */

    private User getUser(String email, Role role) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "User not found"));

        if (user.getRole() != role) {

            throw new UnauthorizedActionException(
                    "Access denied");
        }

        if (!user.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return user;
    }


    /* =====================================
       VALIDATE BOOKING ID
    ===================================== */

    private void validateBookingId(Long bookingId) {

        if (bookingId == null || bookingId <= 0) {

            throw new BadRequestException(
                    "Invalid booking ID");
        }
    }


    /* =====================================
       VALIDATE CUSTOMER BOOKING
    ===================================== */

    private Booking getCustomerBooking(
            Long bookingId, String email) {

        validateBookingId(bookingId);

        User customer = getUser(email, Role.CUSTOMER);

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));

        if (!booking.getCustomer().getId()
                .equals(customer.getId())) {

            throw new UnauthorizedActionException(
                    "You cannot access this booking");
        }

        if (booking.getStatus() != BookingStatus.COMPLETED) {

            throw new BadRequestException(
                    "Ride is not completed yet");
        }

        return booking;
    }


    /* =====================================
       CONVERT RUPEES TO PAISE
    ===================================== */

    private long toPaise(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {

            throw new BadRequestException(
                    "Invalid payment amount");
        }

        try {

            return amount
                    .multiply(BigDecimal.valueOf(100))
                    .longValueExact();

        } catch (ArithmeticException e) {

            throw new BadRequestException(
                    "Invalid payment amount precision");
        }
    }


    /* =====================================
       CHECK EXISTING PAYMENT
    ===================================== */

    private void checkAlreadyPaid(Long bookingId) {

        if (paymentRepository.existsByBookingIdAndStatus(
                bookingId, PaymentStatus.PAID)) {

            throw new BadRequestException(
                    "Payment already completed");
        }
    }


    /* =====================================
       GET PENDING PAYMENT
    ===================================== */

    private Payment getPendingPayment(Long bookingId) {

        return paymentRepository
                .findByBookingIdOrderByCreatedAtDesc(bookingId)
                .stream()
                .filter(payment ->
                    payment.getStatus() == PaymentStatus.PENDING)
                .findFirst()
                .orElse(null);
    }


    /* =====================================
       VALIDATE PAYMENT AMOUNT
    ===================================== */

    private void validatePaymentAmount(
            Payment payment, Booking booking) {

        long paymentAmount = toPaise(payment.getAmount());

        long bookingAmount = toPaise(booking.getFare());

        if (paymentAmount != bookingAmount) {

            throw new BadRequestException(
                    "Payment amount does not match booking fare");
        }

        if (!"INR".equals(payment.getCurrency())) {

            throw new BadRequestException(
                    "Invalid payment currency");
        }
    }


    /* =====================================
       VALIDATE PAYMENT VERIFICATION DTO
    ===================================== */

    private void validateVerification(
            PaymentVerificationDTO dto) {

        if (dto == null) {

            throw new BadRequestException(
                    "Payment verification details are required");
        }

        validateBookingId(dto.getBookingId());

        if (dto.getRazorpayOrderId() == null ||
                dto.getRazorpayOrderId().isBlank()) {

            throw new BadRequestException(
                    "Razorpay order ID is required");
        }

        if (dto.getRazorpayPaymentId() == null ||
                dto.getRazorpayPaymentId().isBlank()) {

            throw new BadRequestException(
                    "Razorpay payment ID is required");
        }

        if (dto.getRazorpaySignature() == null ||
                !dto.getRazorpaySignature()
                    .matches("[a-fA-F0-9]{64}")) {

            throw new BadRequestException(
                    "Invalid payment signature");
        }

        if (!dto.getRazorpayOrderId()
                .matches("order_[a-zA-Z0-9]{1,100}")) {

            throw new BadRequestException(
                    "Invalid Razorpay order ID");
        }

        if (!dto.getRazorpayPaymentId()
                .matches("pay_[a-zA-Z0-9]{1,100}")) {

            throw new BadRequestException(
                    "Invalid Razorpay payment ID");
        }
    }


    /* =====================================
       CREATE RAZORPAY ORDER
    ===================================== */

    @Override
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER')")
    public PaymentOrderDTO createOrder(
            Long bookingId, String email) {

        Booking booking = getCustomerBooking(
                bookingId, email);

        checkAlreadyPaid(bookingId);

        Payment existing = getPendingPayment(bookingId);


        // Reuse Existing Pending Order

        if (existing != null) {

            if (existing.getPaymentMethod()
                    != PaymentMethod.ONLINE) {

                throw new BadRequestException(
                        "Cash payment is already pending");
            }

            validatePaymentAmount(existing, booking);

            if (existing.getRazorpayOrderId() == null ||
                    existing.getRazorpayOrderId().isBlank()) {

                throw new BadRequestException(
                        "Existing payment order is invalid");
            }

            return new PaymentOrderDTO(
                    bookingId,
                    existing.getRazorpayOrderId(),
                    keyId,
                    toPaise(existing.getAmount()),
                    existing.getCurrency());
        }


        // Calculate Payment Amount From Database

        long amount = toPaise(booking.getFare());

        try {

            JSONObject options = new JSONObject();

            options.put("amount", amount);
            options.put("currency", "INR");
            options.put("receipt", "RID_" + bookingId);


            // Create Razorpay Order

            Order order =
                    razorpayClient.orders.create(options);

            String orderId = order.get("id");

            if (orderId == null || orderId.isBlank()) {

                throw new BadRequestException(
                        "Unable to create valid payment order");
            }


            // Create Payment Record

            Payment payment = new Payment();

            payment.setBooking(booking);
            payment.setAmount(booking.getFare());
            payment.setCurrency("INR");
            payment.setPaymentMethod(PaymentMethod.ONLINE);
            payment.setStatus(PaymentStatus.PENDING);
            payment.setRazorpayOrderId(orderId);

            paymentRepository.save(payment);

            logger.info(
                    "Online payment order created. Booking ID: {}",
                    bookingId);

            return new PaymentOrderDTO(
                    bookingId,
                    orderId,
                    keyId,
                    amount,
                    "INR");

        } catch (RazorpayException e) {

            logger.warn(
                    "Razorpay order creation failed. Booking ID: {}",
                    bookingId);

            throw new BadRequestException(
                    "Unable to create payment order. Try again.");
        }
    }


    /* =====================================
       VERIFY ONLINE PAYMENT
    ===================================== */

    @Override
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER')")
    public Payment verifyPayment(
            PaymentVerificationDTO dto,
            String email) {

        validateVerification(dto);

        Booking booking = getCustomerBooking(
                dto.getBookingId(), email);


        // Find Existing Payment Order

        Payment payment = paymentRepository
                .findByRazorpayOrderId(dto.getRazorpayOrderId())
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Payment order not found"));


        // Verify Payment Ownership

        if (!payment.getBooking().getId()
                .equals(booking.getId())) {

            throw new UnauthorizedActionException(
                    "Invalid booking payment");
        }


        // Verify Payment Method

        if (payment.getPaymentMethod()
                != PaymentMethod.ONLINE) {

            throw new BadRequestException(
                    "Invalid payment method");
        }

        validatePaymentAmount(payment, booking);

        try {

            // Verify Razorpay Signature

            JSONObject attributes = new JSONObject();

            attributes.put(
                    "razorpay_order_id",
                    payment.getRazorpayOrderId());

            attributes.put(
                    "razorpay_payment_id",
                    dto.getRazorpayPaymentId());

            attributes.put(
                    "razorpay_signature",
                    dto.getRazorpaySignature());

            boolean valid = Utils.verifyPaymentSignature(
                    attributes, keySecret);

            if (!valid) {

                logger.warn(
                        "Invalid payment signature. Booking ID: {}",
                        booking.getId());

                throw new BadRequestException(
                        "Invalid payment signature");
            }


            // Idempotent Payment Verification

            if (payment.getStatus() == PaymentStatus.PAID) {

                if (dto.getRazorpayPaymentId().equals(
                        payment.getRazorpayPaymentId())) {

                    return payment;
                }

                throw new BadRequestException(
                        "Payment already completed");
            }

            checkAlreadyPaid(booking.getId());


            // Validate Payment Status

            if (payment.getStatus() != PaymentStatus.PENDING) {

                throw new BadRequestException(
                        "Invalid payment status");
            }


            // Prevent Duplicate Razorpay Payment ID

            paymentRepository
                    .findByRazorpayPaymentId(
                            dto.getRazorpayPaymentId())
                    .ifPresent(existing -> {

                        if (!existing.getId()
                                .equals(payment.getId())) {

                            throw new BadRequestException(
                                    "Payment ID already used");
                        }
                    });


            // Fetch Payment Directly From Razorpay

            com.razorpay.Payment gatewayPayment =
                    razorpayClient.payments.fetch(
                            dto.getRazorpayPaymentId());

            String gatewayOrderId =
                    gatewayPayment.get("order_id");

            String gatewayStatus =
                    gatewayPayment.get("status");

            String currency =
                    gatewayPayment.get("currency");

            Number gatewayAmount =
                    gatewayPayment.get("amount");


            // Verify Gateway Order ID

            if (!payment.getRazorpayOrderId()
                    .equals(gatewayOrderId)) {

                throw new BadRequestException(
                        "Payment order mismatch");
            }


            // Verify Gateway Amount

            if (gatewayAmount == null ||
                    new BigDecimal(gatewayAmount.toString())
                        .compareTo(BigDecimal.valueOf(
                            toPaise(payment.getAmount()))) != 0) {

                throw new BadRequestException(
                        "Payment amount mismatch");
            }


            // Verify Currency

            if (!"INR".equals(currency)) {

                throw new BadRequestException(
                        "Invalid payment currency");
            }


            // Verify Captured Payment Status

            if (!"captured".equals(gatewayStatus)) {

                throw new BadRequestException(
                        "Payment is not captured yet");
            }


            // Update Payment Record

            payment.setRazorpayPaymentId(
                    dto.getRazorpayPaymentId());

            payment.setRazorpaySignature(
                    dto.getRazorpaySignature());

            payment.setStatus(PaymentStatus.PAID);

            payment.setPaidAt(LocalDateTime.now());

            Payment savedPayment =
                    paymentRepository.save(payment);

            logger.info(
                    "Online payment verified. Booking ID: {}, Payment ID: {}",
                    booking.getId(),
                    savedPayment.getId());

            return savedPayment;

        } catch (RazorpayException e) {

            logger.warn(
                    "Razorpay payment verification failed. Booking ID: {}",
                    booking.getId());

            throw new BadRequestException(
                    "Payment verification failed. Try again.");
        }
    }


    /* =====================================
       REQUEST CASH PAYMENT
    ===================================== */

    @Override
    @Transactional
    @PreAuthorize("hasRole('CUSTOMER')")
    public Payment requestCashPayment(
            Long bookingId, String email) {

        Booking booking = getCustomerBooking(
                bookingId, email);

        checkAlreadyPaid(bookingId);

        toPaise(booking.getFare());

        Payment existing = getPendingPayment(bookingId);

        if (existing != null) {

            if (existing.getPaymentMethod()
                    == PaymentMethod.CASH) {

                validatePaymentAmount(existing, booking);

                return existing;
            }

            throw new BadRequestException(
                    "Online payment is already pending");
        }


        // Create Cash Payment Record

        Payment payment = new Payment();

        payment.setBooking(booking);
        payment.setAmount(booking.getFare());
        payment.setCurrency("INR");
        payment.setPaymentMethod(PaymentMethod.CASH);
        payment.setStatus(PaymentStatus.PENDING);

        Payment savedPayment =
                paymentRepository.save(payment);

        logger.info(
                "Cash payment requested. Booking ID: {}",
                bookingId);

        return savedPayment;
    }


    /* =====================================
       DRIVER CONFIRMS CASH PAYMENT
    ===================================== */

    @Override
    @Transactional
    @PreAuthorize("hasRole('DRIVER')")
    public void confirmCashPayment(
            Long bookingId, String driverEmail) {

        validateBookingId(bookingId);

        User driver = getUser(driverEmail, Role.DRIVER);


        // Lock Booking Record

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));


        // Verify Assigned Driver

        if (booking.getDriver() == null ||
                !booking.getDriver().getId()
                        .equals(driver.getId())) {

            throw new UnauthorizedActionException(
                    "You cannot confirm this payment");
        }


        // Verify Ride Status

        if (booking.getStatus() != BookingStatus.COMPLETED) {

            throw new BadRequestException(
                    "Ride is not completed");
        }

        checkAlreadyPaid(bookingId);


        // Find Pending Cash Payment

        Payment payment = getPendingPayment(bookingId);

        if (payment == null ||
                payment.getPaymentMethod()
                        != PaymentMethod.CASH) {

            throw new BadRequestException(
                    "No pending cash payment found");
        }

        validatePaymentAmount(payment, booking);


        // Mark Cash Payment As Paid

        payment.setStatus(PaymentStatus.PAID);

        payment.setPaidAt(LocalDateTime.now());

        paymentRepository.save(payment);

        logger.info(
                "Cash payment confirmed. Booking ID: {}, Driver ID: {}",
                bookingId,
                driver.getId());
    }


    /* =====================================
       CUSTOMER TRANSACTION HISTORY
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('CUSTOMER')")
    public List<Payment> getCustomerTransactions(
            String email) {

        User customer = getUser(email, Role.CUSTOMER);

        return paymentRepository
                .findByBookingCustomerIdOrderByCreatedAtDesc(
                        customer.getId());
    }


    /* =====================================
       ADMIN PAYMENT HISTORY
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public List<Payment> getAllPayments() {

        return paymentRepository
                .findAllByOrderByCreatedAtDesc();
    }
}