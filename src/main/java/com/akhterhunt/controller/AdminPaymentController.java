package com.akhterhunt.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.akhterhunt.entity.User;

import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.AdminPaymentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/admin/payments")
@RequiredArgsConstructor
public class AdminPaymentController {

    private final AdminPaymentService adminPaymentService;

    private final UserRepository userRepository;


    /* =====================================
       VERIFY AUTHENTICATED ADMIN
    ===================================== */

    private void verifyAdminAccess(
            Principal principal) {

        if (principal == null ||
                principal.getName() == null ||
                principal.getName().isBlank()) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        User admin = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                    new UnauthorizedActionException(
                            "Admin account not found"));

        if (admin.getRole() != Role.ADMIN) {

            throw new UnauthorizedActionException(
                    "Admin access required");
        }

        if (!admin.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }
    }


    /* =====================================
       ADMIN PAYMENT MANAGEMENT
    ===================================== */

    @GetMapping
    public String payments(

            Principal principal,

            Model model) {


        // Verify Admin Authorization

        verifyAdminAccess(principal);


        // Payment Dashboard Statistics

        model.addAllAttributes(
                adminPaymentService.getPaymentStats());


        // All Payment Transactions

        model.addAttribute(
                "payments",
                adminPaymentService.getAllPayments());

        return "admin/payments";
    }

}