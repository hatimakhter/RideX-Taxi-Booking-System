package com.akhterhunt.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.akhterhunt.entity.User;

import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/driver/payment")
@RequiredArgsConstructor
public class DriverPaymentController {

    private final PaymentService paymentService;

    private final UserRepository userRepository;


    /* =====================================
       VERIFY AUTHENTICATED DRIVER
    ===================================== */

    private User getAuthenticatedDriver(
            Principal principal) {

        if (principal == null ||
                principal.getName() == null ||
                principal.getName().isBlank()) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        User driver = userRepository
                .findByEmail(principal.getName())
                .orElseThrow(() ->
                    new UnauthorizedActionException(
                            "Driver account not found"));

        if (driver.getRole() != Role.DRIVER) {

            throw new UnauthorizedActionException(
                    "Driver access required");
        }

        if (!driver.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return driver;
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
       CONFIRM CASH PAYMENT
    ===================================== */

    @PostMapping("/confirm-cash/{bookingId}")
    public String confirmCashPayment(

            @PathVariable("bookingId")
            Long bookingId,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        User driver =
                getAuthenticatedDriver(principal);

        try {

            validateBookingId(bookingId);


            // Confirm Cash Payment

            paymentService.confirmCashPayment(
                    bookingId,
                    driver.getEmail());


            // Success Message

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Cash payment confirmed successfully!");

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/driver/my-rides";
    }

}