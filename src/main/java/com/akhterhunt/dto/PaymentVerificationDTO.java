package com.akhterhunt.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentVerificationDTO {

    /* =====================================
       BOOKING ID
    ===================================== */

    @NotNull(message = "Booking ID is required")
    @Positive(message = "Invalid booking ID")
    private Long bookingId;


    /* =====================================
       RAZORPAY ORDER ID
    ===================================== */

    @NotBlank(message = "Razorpay order ID is required")
    @Size(
        max = 106,
        message = "Invalid Razorpay order ID length"
    )
    @Pattern(
        regexp = "^order_[a-zA-Z0-9]{1,100}$",
        message = "Invalid Razorpay order ID"
    )
    private String razorpayOrderId;


    /* =====================================
       RAZORPAY PAYMENT ID
    ===================================== */

    @NotBlank(message = "Razorpay payment ID is required")
    @Size(
        max = 104,
        message = "Invalid Razorpay payment ID length"
    )
    @Pattern(
        regexp = "^pay_[a-zA-Z0-9]{1,100}$",
        message = "Invalid Razorpay payment ID"
    )
    private String razorpayPaymentId;


    /* =====================================
       RAZORPAY SIGNATURE
    ===================================== */

    @NotBlank(message = "Payment signature is required")
    @Pattern(
        regexp = "^[a-fA-F0-9]{64}$",
        message = "Invalid payment signature"
    )
    private String razorpaySignature;

}