package com.akhterhunt.service.impl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;
import org.json.JSONException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Payment;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.PaymentMethod;
import com.akhterhunt.enums.PaymentStatus;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.BookingRepository;
import com.akhterhunt.repository.PaymentRepository;

import com.akhterhunt.service.RazorpayWebhookService;

@Service
@RequiredArgsConstructor
public class RazorpayWebhookServiceImpl
        implements RazorpayWebhookService {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    RazorpayWebhookServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;


    /* =====================================
       PROCESS RAZORPAY WEBHOOK
    ===================================== */

    @Override
    @Transactional
    public void processWebhook(
            byte[] payload,
            String signature) {

        // Step 1: Validate request

        if (payload == null || payload.length == 0) {

            throw new BadRequestException(
                    "Empty webhook payload");
        }


        // Step 2: Verify webhook signature

        if (!verifySignature(payload, signature)) {

            logger.warn(
                    "Invalid Razorpay webhook signature");

            throw new UnauthorizedActionException(
                    "Invalid webhook signature");
        }


        try {

            // Step 3: Parse webhook payload

            JSONObject webhook = new JSONObject(
                    new String(
                            payload,
                            StandardCharsets.UTF_8));


            String event = webhook.getString("event");


            logger.info(
                    "Razorpay webhook received: {}", event);


            // Step 4: Process captured payments only

            if (!"payment.captured".equals(event)) {

                logger.info(
                        "Ignoring webhook event: {}", event);

                return;
            }


            // Step 5: Extract payment information

            JSONObject paymentEntity = webhook
                    .getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");


            processCapturedPayment(paymentEntity);

        } catch (JSONException exception) {

            logger.warn("Invalid webhook JSON payload");

            throw new BadRequestException(
                    "Invalid webhook payload");
        }
    }


    /* =====================================
       PROCESS CAPTURED PAYMENT
    ===================================== */

    private void processCapturedPayment(
            JSONObject paymentEntity) {

        String paymentId =
                paymentEntity.getString("id");

        String orderId =
                paymentEntity.getString("order_id");

        String status =
                paymentEntity.getString("status");

        String currency =
                paymentEntity.getString("currency");

        BigDecimal gatewayAmount =
                paymentEntity.getBigDecimal("amount");


        // Validate Razorpay payment ID

        if (!paymentId.matches(
                "^pay_[a-zA-Z0-9]{1,100}$")) {

            throw new BadRequestException(
                    "Invalid Razorpay payment ID");
        }


        // Validate Razorpay order ID

        if (!orderId.matches(
                "^order_[a-zA-Z0-9]{1,100}$")) {

            throw new BadRequestException(
                    "Invalid Razorpay order ID");
        }


        // Validate captured status

        if (!"captured".equals(status)) {

            throw new BadRequestException(
                    "Payment is not captured");
        }


        // Validate currency

        if (!"INR".equals(currency)) {

            throw new BadRequestException(
                    "Invalid payment currency");
        }


        // Validate gateway amount

        if (gatewayAmount.signum() <= 0) {

            throw new BadRequestException(
                    "Invalid gateway payment amount");
        }


        // Find existing payment order

        Payment existingPayment = paymentRepository
                .findByRazorpayOrderId(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment order not found"));


        Long bookingId =
                existingPayment.getBooking().getId();


        // Lock booking to prevent concurrent updates

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found"));


        // Read latest payment state using locking query

        Payment payment = paymentRepository
                .findByIdForUpdate(existingPayment.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found"));


        /*
         * Refresh is handled below because the payment
         * may already exist in the persistence context.
         */

        entityManager.refresh(payment);


        // Validate booking

        if (!bookingId.equals(
                payment.getBooking().getId())) {

            throw new BadRequestException(
                    "Payment booking mismatch");
        }


        if (!orderId.equals(
                payment.getRazorpayOrderId())) {

            throw new BadRequestException(
                    "Payment order mismatch");
        }


        if (booking.getStatus()
                != BookingStatus.COMPLETED) {

            throw new BadRequestException(
                    "Ride is not completed");
        }


        // Validate payment method

        if (payment.getPaymentMethod()
                != PaymentMethod.ONLINE) {

            throw new BadRequestException(
                    "Invalid payment method");
        }


        // Validate stored currency

        if (!currency.equals(payment.getCurrency())) {

            throw new BadRequestException(
                    "Payment currency mismatch");
        }


        // Validate payment amount

        long expectedAmount =
                toPaise(payment.getAmount());

        long bookingAmount =
                toPaise(booking.getFare());


        if (expectedAmount != bookingAmount) {

            throw new BadRequestException(
                    "Payment amount does not match booking fare");
        }


        if (gatewayAmount.compareTo(
                BigDecimal.valueOf(expectedAmount)) != 0) {

            throw new BadRequestException(
                    "Payment amount mismatch");
        }


        // Idempotency: already processed payment

        if (payment.getStatus() == PaymentStatus.PAID) {

            if (paymentId.equals(
                    payment.getRazorpayPaymentId())) {

                logger.info(
                        "Webhook already processed: {}",
                        paymentId);

                return;
            }

            throw new BadRequestException(
                    "Booking already paid with another payment");
        }


        // Only pending payments can be recovered

        if (payment.getStatus()
                != PaymentStatus.PENDING) {

            throw new BadRequestException(
                    "Invalid payment status");
        }


        // Prevent multiple paid records for same booking

        if (paymentRepository.existsByBookingIdAndStatus(
                bookingId,
                PaymentStatus.PAID)) {

            throw new BadRequestException(
                    "Booking payment already completed");
        }


        // Prevent duplicate Razorpay payment IDs

        paymentRepository
                .findByRazorpayPaymentId(paymentId)
                .ifPresent(duplicate -> {

                    if (!duplicate.getId().equals(
                            payment.getId())) {

                        throw new BadRequestException(
                                "Payment ID already used");
                    }
                });


        // Update payment

        payment.setRazorpayPaymentId(paymentId);

        payment.setStatus(PaymentStatus.PAID);

        payment.setPaidAt(LocalDateTime.now());


        // Save recovered payment

        paymentRepository.save(payment);


        logger.info(
                "Webhook payment recovered. Booking ID: {}, "
                + "Payment ID: {}",
                bookingId,
                paymentId);
    }


    /* =====================================
       VERIFY WEBHOOK SIGNATURE
    ===================================== */

    private boolean verifySignature(
            byte[] payload,
            String signature) {

        if (signature == null ||
                !signature.matches("^[a-fA-F0-9]{64}$")) {

            return false;
        }


        if (webhookSecret == null ||
                webhookSecret.isBlank()) {

            throw new IllegalStateException(
                    "Razorpay webhook secret is not configured");
        }


        try {

            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey =
                    new SecretKeySpec(
                            webhookSecret.getBytes(
                                    StandardCharsets.UTF_8),
                            "HmacSHA256");

            mac.init(secretKey);


            byte[] expectedSignature =
                    mac.doFinal(payload);


            byte[] receivedSignature =
                    HexFormat.of().parseHex(signature);


            return MessageDigest.isEqual(
                    expectedSignature,
                    receivedSignature);

        } catch (java.security.GeneralSecurityException exception) {

            throw new IllegalStateException(
                    "Webhook signature verification failed",
                    exception);
        }
    }


    /* =====================================
       CONVERT RUPEES TO PAISE
    ===================================== */

    private long toPaise(BigDecimal amount) {

        if (amount == null ||
                amount.signum() <= 0) {

            throw new BadRequestException(
                    "Invalid payment amount");
        }


        try {

            return amount
                    .multiply(BigDecimal.valueOf(100))
                    .longValueExact();

        } catch (ArithmeticException exception) {

            throw new BadRequestException(
                    "Invalid payment amount precision");
        }
    }


    /* =====================================
       JPA ENTITY MANAGER
    ===================================== */

    @jakarta.persistence.PersistenceContext
    private jakarta.persistence.EntityManager entityManager;

}