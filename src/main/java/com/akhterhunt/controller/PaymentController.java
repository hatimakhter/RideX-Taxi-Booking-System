package com.akhterhunt.controller;

import java.security.Principal;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.akhterhunt.dto.PaymentOrderDTO;
import com.akhterhunt.dto.PaymentVerificationDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Payment;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.PaymentStatus;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.BookingRepository;
import com.akhterhunt.repository.PaymentRepository;
import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.PaymentService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/customer/payment")
@RequiredArgsConstructor
public class PaymentController {

    private static final Logger logger =
            LoggerFactory.getLogger(PaymentController.class);

    private final PaymentService paymentService;

    private final BookingRepository bookingRepository;

    private final PaymentRepository paymentRepository;

    private final UserRepository userRepository;


    /* =====================================
       VERIFY AUTHENTICATED CUSTOMER
    ===================================== */

    private User getAuthenticatedCustomer(
            Principal principal) {

        if (principal == null ||
                principal.getName() == null ||
                principal.getName().isBlank()) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        User customer = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                    new UnauthorizedActionException(
                            "Customer account not found"));

        if (customer.getRole() != Role.CUSTOMER) {

            throw new UnauthorizedActionException(
                    "Customer access required");
        }

        if (!customer.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return customer;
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
       VALIDATE PAYMENT ID
    ===================================== */

    private void validatePaymentId(Long paymentId) {

        if (paymentId == null || paymentId <= 0) {

            throw new BadRequestException(
                    "Invalid payment ID");
        }
    }


    /* =====================================
       GET CUSTOMER BOOKING
    ===================================== */

    private Booking getCustomerBooking(
            Long bookingId,
            User customer) {

        validateBookingId(bookingId);

        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));


        // Verify Booking Ownership

        if (booking.getCustomer() == null ||
                !customer.getId().equals(
                    booking.getCustomer().getId())) {

            throw new UnauthorizedActionException(
                    "You cannot access this booking");
        }


        // Payment Allowed Only For Completed Rides

        if (booking.getStatus() !=
                BookingStatus.COMPLETED) {

            throw new BadRequestException(
                    "Payment is available only for completed rides");
        }

        return booking;
    }


    /* =====================================
       COMMON JSON ERROR RESPONSE
    ===================================== */

    private ResponseEntity<Map<String, Object>> errorResponse(
            HttpStatus status,
            String message) {

        return ResponseEntity
                .status(status)
                .body(Map.of(
                        "success", false,
                        "message", message
                ));
    }


    /* =====================================
       PAYMENT PAGE
    ===================================== */

    @GetMapping("/{bookingId}")
    public String paymentPage(

            @PathVariable("bookingId")
            Long bookingId,

            Principal principal,

            Model model) {

        User customer =
                getAuthenticatedCustomer(principal);

        Booking booking =
                getCustomerBooking(
                        bookingId,
                        customer);


        // Check Existing Successful Payment

        boolean paid = paymentRepository
                .existsByBookingIdAndStatus(
                        bookingId,
                        PaymentStatus.PAID);


        // Payment Page Attributes

        model.addAttribute(
                "booking",
                booking);

        model.addAttribute(
                "paid",
                paid);

        return "customer/payment";
    }


    /* =====================================
       CREATE ONLINE PAYMENT ORDER
    ===================================== */

    @PostMapping("/create-order/{bookingId}")
    @ResponseBody
    public ResponseEntity<?> createOrder(

            @PathVariable("bookingId")
            Long bookingId,

            Principal principal) {

        try {

            User customer =
                    getAuthenticatedCustomer(principal);

            validateBookingId(bookingId);


            // Create Razorpay Order

            PaymentOrderDTO order =
                    paymentService.createOrder(
                            bookingId,
                            customer.getEmail());

            return ResponseEntity.ok(order);

        } catch (BadRequestException e) {

            return errorResponse(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage());

        } catch (UnauthorizedActionException e) {

            return errorResponse(
                    HttpStatus.FORBIDDEN,
                    "You cannot perform this payment action");

        } catch (ResourceNotFoundException e) {

            return errorResponse(
                    HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }


    /* =====================================
       VERIFY ONLINE PAYMENT
    ===================================== */

    @PostMapping("/verify")
    @ResponseBody
    public ResponseEntity<?> verifyPayment(

            @Valid @RequestBody
            PaymentVerificationDTO dto,

            BindingResult result,

            Principal principal) {

        try {

            User customer =
                    getAuthenticatedCustomer(principal);


            // Validate Razorpay Payment Information

            if (result.hasErrors()) {

                logger.warn(
                    "Payment verification validation failed. Customer ID: {}",
                    customer.getId());

                String message = result.getFieldErrors()
                        .stream()
                        .map(error -> error.getDefaultMessage())
                        .filter(error -> error != null)
                        .findFirst()
                        .orElse("Invalid payment verification request");

                return errorResponse(
                        HttpStatus.BAD_REQUEST,
                        message);
            }


            // Verify Payment Through Service Layer

            Payment payment =
                    paymentService.verifyPayment(
                            dto,
                            customer.getEmail());


            // Successful Payment Response

            return ResponseEntity.ok(Map.of(

                    "success", true,

                    "paymentId", payment.getId(),

                    "message", "Payment successful"

            ));

        } catch (BadRequestException e) {

            return errorResponse(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage());

        } catch (UnauthorizedActionException e) {

            return errorResponse(
                    HttpStatus.FORBIDDEN,
                    "You cannot verify this payment");

        } catch (ResourceNotFoundException e) {

            return errorResponse(
                    HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }


    /* =====================================
       REQUEST CASH PAYMENT
    ===================================== */

    @PostMapping("/cash/{bookingId}")
    @ResponseBody
    public ResponseEntity<?> cashPayment(

            @PathVariable("bookingId")
            Long bookingId,

            Principal principal) {

        try {

            User customer =
                    getAuthenticatedCustomer(principal);

            validateBookingId(bookingId);


            // Create Pending Cash Payment

            Payment payment =
                    paymentService.requestCashPayment(
                            bookingId,
                            customer.getEmail());


            // Cash Payment Response

            return ResponseEntity.ok(Map.of(

                    "success", true,

                    "paymentId", payment.getId(),

                    "message",
                    "Cash payment awaiting driver confirmation"

            ));

        } catch (BadRequestException e) {

            return errorResponse(
                    HttpStatus.BAD_REQUEST,
                    e.getMessage());

        } catch (UnauthorizedActionException e) {

            return errorResponse(
                    HttpStatus.FORBIDDEN,
                    "You cannot request payment for this booking");

        } catch (ResourceNotFoundException e) {

            return errorResponse(
                    HttpStatus.NOT_FOUND,
                    e.getMessage());
        }
    }


    /* =====================================
       TRANSACTION HISTORY
    ===================================== */

    @GetMapping("/transactions")
    public String transactions(

            Principal principal,

            Model model) {

        User customer =
                getAuthenticatedCustomer(principal);

        model.addAttribute(

                "payments",

                paymentService.getCustomerTransactions(
                        customer.getEmail())

        );

        return "customer/transactions";
    }


    /* =====================================
       PAYMENT SUCCESS PAGE
    ===================================== */

    @GetMapping("/success/{paymentId}")
    public String paymentSuccess(

            @PathVariable("paymentId")
            Long paymentId,

            Principal principal,

            Model model) {

        User customer =
                getAuthenticatedCustomer(principal);

        validatePaymentId(paymentId);


        // Find Payment

        Payment payment = paymentRepository
                .findById(paymentId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Payment not found"));


        // Verify Payment Ownership

        if (payment.getBooking() == null ||
                payment.getBooking().getCustomer() == null ||
                !customer.getId().equals(
                    payment.getBooking()
                        .getCustomer()
                        .getId())) {

            throw new UnauthorizedActionException(
                    "You cannot access this payment");
        }


        // Verify Successful Payment Status

        if (payment.getStatus() != PaymentStatus.PAID) {

            throw new BadRequestException(
                    "Payment has not been completed");
        }


        // Payment Success Page Attributes

        model.addAttribute(
                "payment",
                payment);

        return "customer/payment-success";
    }

}