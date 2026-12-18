package com.akhterhunt.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.akhterhunt.entity.User;

import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.ReviewService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/driver/reviews")
@RequiredArgsConstructor
public class DriverReviewController {

    private final ReviewService reviewService;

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
                    new ResourceNotFoundException(
                            "Driver not found"));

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
       DRIVER RATINGS AND REVIEWS
    ===================================== */

    @GetMapping
    public String reviews(

            Principal principal,

            Model model) {

        User driver =
                getAuthenticatedDriver(principal);

        String email = driver.getEmail();


        // Driver Rating Statistics

        model.addAllAttributes(
                reviewService.getDriverRatingStats(
                        email));


        // Customer Reviews For Current Driver

        model.addAttribute(
                "reviews",
                reviewService.getDriverReviews(
                        email));

        return "driver/reviews";
    }

}