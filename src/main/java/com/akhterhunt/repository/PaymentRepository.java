package com.akhterhunt.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.akhterhunt.entity.Payment;
import com.akhterhunt.enums.PaymentMethod;
import com.akhterhunt.enums.PaymentStatus;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    List<Payment> findByBookingIdOrderByCreatedAtDesc(
            Long bookingId);

    @Query("SELECT p FROM Payment p WHERE p.razorpayOrderId = :razorpayOrderId")
	Optional<Payment> findByRazorpayOrderId(
            String razorpayOrderId);

    Optional<Payment> findByRazorpayPaymentId(
            String razorpayPaymentId);

    boolean existsByBookingIdAndStatus(
            Long bookingId,
            PaymentStatus status);

    boolean existsByBookingIdAndPaymentMethodAndStatus(
            Long bookingId,
            PaymentMethod paymentMethod,
            PaymentStatus status);

    List<Payment> findByBookingCustomerIdOrderByCreatedAtDesc(
            Long customerId);

    List<Payment> findAllByOrderByCreatedAtDesc();

    long countByStatus(PaymentStatus status);

    long countByPaymentMethodAndStatus(
            PaymentMethod paymentMethod,
            PaymentStatus status);

    // Total Revenue

    @Query("""
        SELECT SUM(p.amount)
        FROM Payment p
        WHERE p.status = :status
        """)
    BigDecimal calculateTotalRevenue(
            @Param("status") PaymentStatus status);

    // Revenue by Payment Method

    @Query("""
        SELECT SUM(p.amount)
        FROM Payment p
        WHERE p.paymentMethod = :method
        AND p.status = :status
        """)
    BigDecimal calculateRevenueByMethod(
            @Param("method") PaymentMethod method,
            @Param("status") PaymentStatus status);

    // All Payments with Customer and Driver Details

    @Query("""
        SELECT p FROM Payment p
        JOIN FETCH p.booking b
        JOIN FETCH b.customer
        LEFT JOIN FETCH b.driver
        ORDER BY p.createdAt DESC
        """)
    List<Payment> findAllPaymentsForAdmin();

    // Payment Lock

    @Query(value = """
        SELECT * FROM payments
        WHERE id = :id FOR UPDATE
        """, nativeQuery = true)
    Optional<Payment> findByIdForUpdate(
            @Param("id") Long id);
}