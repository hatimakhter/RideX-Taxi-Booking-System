package com.akhterhunt.service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.akhterhunt.entity.Payment;
import com.akhterhunt.enums.PaymentMethod;
import com.akhterhunt.enums.PaymentStatus;
import com.akhterhunt.repository.PaymentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminPaymentService {

    private final PaymentRepository paymentRepository;


    /* =====================================
       PAYMENT STATISTICS
    ===================================== */

    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentStats() {

        Map<String, Object> stats =
                new LinkedHashMap<>();


        // Total Transactions

        stats.put("totalTransactions",
                paymentRepository.count());


        // Successful Payments

        stats.put("successfulPayments",
                paymentRepository.countByStatus(
                        PaymentStatus.PAID));


        // Pending Payments

        stats.put("pendingPayments",
                paymentRepository.countByStatus(
                        PaymentStatus.PENDING));


        // Failed Payments

        stats.put("failedPayments",
                paymentRepository.countByStatus(
                        PaymentStatus.FAILED));


        // Refunded Payments

        stats.put("refundedPayments",
                paymentRepository.countByStatus(
                        PaymentStatus.REFUNDED));


        // Total Revenue

        BigDecimal totalRevenue =
                paymentRepository.calculateTotalRevenue(
                        PaymentStatus.PAID);


        // Online Revenue

        BigDecimal onlineRevenue =
                paymentRepository.calculateRevenueByMethod(
                        PaymentMethod.ONLINE,
                        PaymentStatus.PAID);


        // Cash Revenue

        BigDecimal cashRevenue =
                paymentRepository.calculateRevenueByMethod(
                        PaymentMethod.CASH,
                        PaymentStatus.PAID);


        // Add Revenue Statistics

        stats.put("totalRevenue",
                safeAmount(totalRevenue));

        stats.put("onlineRevenue",
                safeAmount(onlineRevenue));

        stats.put("cashRevenue",
                safeAmount(cashRevenue));


        return stats;
    }


    /* =====================================
       GET ALL PAYMENT TRANSACTIONS
    ===================================== */

    @Transactional(readOnly = true)
    public List<Payment> getAllPayments() {

        return paymentRepository
                .findAllPaymentsForAdmin();
    }


    /* =====================================
       HANDLE NULL REVENUE
    ===================================== */

    private BigDecimal safeAmount(BigDecimal amount) {

        return amount == null
                ? BigDecimal.ZERO
                : amount;
    }
}