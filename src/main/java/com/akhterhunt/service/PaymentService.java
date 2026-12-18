package com.akhterhunt.service;

import java.util.List;

import com.akhterhunt.dto.PaymentOrderDTO;
import com.akhterhunt.dto.PaymentVerificationDTO;
import com.akhterhunt.entity.Payment;

public interface PaymentService {

    PaymentOrderDTO createOrder(
            Long bookingId, String email);

    Payment verifyPayment(
            PaymentVerificationDTO dto,
            String email);

    Payment requestCashPayment(
            Long bookingId, String email);

    void confirmCashPayment(
            Long bookingId, String driverEmail);

    List<Payment> getCustomerTransactions(
            String email);

    List<Payment> getAllPayments();
}