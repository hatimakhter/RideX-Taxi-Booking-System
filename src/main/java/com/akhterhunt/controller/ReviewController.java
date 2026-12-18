package com.akhterhunt.controller;

import java.security.Principal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.akhterhunt.dto.ReviewDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.ReviewService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/customer/review")
@RequiredArgsConstructor
public class ReviewController {

    private static final Logger logger =
            LoggerFactory.getLogger(ReviewController.class);

    private final ReviewService reviewService;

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
                    new ResourceNotFoundException(
                            "Customer not found"));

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
       OPEN REVIEW FORM
    ===================================== */

    @GetMapping("/{bookingId}")
    public String reviewForm(

            @PathVariable("bookingId")
            Long bookingId,

            Principal principal,

            Model model,

            RedirectAttributes redirectAttributes) {

        User customer =
                getAuthenticatedCustomer(principal);

        try {

            validateBookingId(bookingId);


            // Verify Booking Eligibility

            Booking booking =
                    reviewService.getReviewableBooking(
                            bookingId,
                            customer.getEmail());


            // Create Review DTO

            ReviewDTO dto = new ReviewDTO();

            dto.setBookingId(bookingId);


            // Send Data To Review Form

            model.addAttribute(
                    "booking",
                    booking);

            model.addAttribute(
                    "review",
                    dto);

            return "customer/review";

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());

            return "redirect:/customer/my-rides";
        }
    }


    /* =====================================
       SUBMIT CUSTOMER REVIEW
    ===================================== */

    @PostMapping("/submit")
    public String submitReview(

            @Valid @ModelAttribute("review")
            ReviewDTO dto,

            BindingResult bindingResult,

            Principal principal,

            Model model,

            RedirectAttributes redirectAttributes) {

        User customer =
                getAuthenticatedCustomer(principal);


        // Invalid Booking ID

        if (bindingResult.hasFieldErrors("bookingId")) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "Invalid booking ID");

            return "redirect:/customer/my-rides";
        }


        /* =====================================
           HANDLE FORM VALIDATION ERRORS
        ===================================== */

        if (bindingResult.hasErrors()) {

            logger.debug(
                    "Review validation failed. Customer ID: {}",
                    customer.getId());

            try {

                validateBookingId(dto.getBookingId());


                // Reload Booking Information

                Booking booking =
                        reviewService.getReviewableBooking(
                                dto.getBookingId(),
                                customer.getEmail());

                model.addAttribute(
                        "booking",
                        booking);

                return "customer/review";

            } catch (BadRequestException e) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        e.getMessage());

                return "redirect:/customer/my-rides";
            }
        }


        /* =====================================
           SAVE VALID REVIEW
        ===================================== */

        try {

            validateBookingId(dto.getBookingId());


            // Submit Review Through Service Layer

            reviewService.submitReview(
                    dto,
                    customer.getEmail());


            // Success Message

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Thank you! Your review has been submitted.");

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/customer/my-rides";
    }

}