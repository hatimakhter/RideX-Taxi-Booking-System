package com.akhterhunt.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.akhterhunt.enums.PaymentMethod;
import com.akhterhunt.enums.PaymentStatus;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "payments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // Booking Details

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;


    // Payment Amount

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;


    // Currency

    @Column(nullable = false, length = 3)
    private String currency = "INR";


    // Payment Method

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod paymentMethod;


    // Payment Status

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;


    // Razorpay Details

    @Column(unique = true)
    private String razorpayOrderId;

    @Column(unique = true)
    private String razorpayPaymentId;

    private String razorpaySignature;


    // Payment Date and Time

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime paidAt;


    // Optimistic Locking

    @Version
    private Long version;


    @PrePersist
    public void onCreate() {

        if (createdAt == null) {

            createdAt = LocalDateTime.now();
        }
    }
}