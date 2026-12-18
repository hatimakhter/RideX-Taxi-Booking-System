package com.akhterhunt.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.akhterhunt.dto.BookingDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Review;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.VehicleType;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.BookingService;
import com.akhterhunt.service.FareService;
import com.akhterhunt.service.ReviewService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/customer")
@RequiredArgsConstructor
public class CustomerController {

    private static final Logger logger =
            LoggerFactory.getLogger(CustomerController.class);

    private final BookingService bookingService;
    private final UserRepository userRepository;
    private final FareService fareService;
    private final ReviewService reviewService;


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
       CUSTOMER DASHBOARD
    ===================================== */

    @GetMapping("/dashboard")
    public String dashboard(
            Principal principal,
            Model model) {

        User customer =
                getAuthenticatedCustomer(principal);

        List<Booking> bookings =
                bookingService.getCustomerBookings(
                        customer.getEmail());


        // Total Rides

        long totalRides = bookings.size();


        // Pending Rides

        long pendingRides = bookings.stream()
                .filter(booking ->
                    booking.getStatus() ==
                        BookingStatus.PENDING)
                .count();


        // Completed Rides

        long completedRides = bookings.stream()
                .filter(booking ->
                    booking.getStatus() ==
                        BookingStatus.COMPLETED)
                .count();


        // Cancelled Rides

        long cancelledRides = bookings.stream()
                .filter(booking ->
                    booking.getStatus() ==
                        BookingStatus.CANCELLED)
                .count();


        // Total Completed Ride Fare

        BigDecimal totalSpent = bookings.stream()
                .filter(booking ->
                    booking.getStatus() ==
                        BookingStatus.COMPLETED)
                .map(Booking::getFare)
                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add);


        // Recent Bookings

        List<Booking> recentBookings =
                bookings.stream()
                    .limit(5)
                    .toList();


        // Dashboard Attributes

        model.addAttribute(
                "customerName",
                customer.getName());

        model.addAttribute(
                "totalRides",
                totalRides);

        model.addAttribute(
                "pendingRides",
                pendingRides);

        model.addAttribute(
                "completedRides",
                completedRides);

        model.addAttribute(
                "cancelledRides",
                cancelledRides);

        model.addAttribute(
                "totalSpent",
                totalSpent);

        model.addAttribute(
                "bookings",
                recentBookings);

        return "customer/dashboard";
    }


    /* =====================================
       BOOK RIDE PAGE
    ===================================== */

    @GetMapping("/book-ride")
    public String bookRidePage(
            Principal principal,
            Model model) {

        getAuthenticatedCustomer(principal);

        model.addAttribute(
                "booking",
                new BookingDTO());

        model.addAttribute(
                "vehicleTypes",
                VehicleType.values());

        return "customer/book-ride";
    }


    /* =====================================
       CREATE NEW BOOKING
    ===================================== */

    @PostMapping("/book-ride")
    public String bookRide(

            @Valid @ModelAttribute("booking")
            BookingDTO bookingDTO,

            BindingResult bindingResult,

            Principal principal,

            Model model,

            RedirectAttributes redirectAttributes) {

        User customer =
                getAuthenticatedCustomer(principal);


        // Vehicle Types Required for Form Rendering

        model.addAttribute(
                "vehicleTypes",
                VehicleType.values());


        // Validate Booking Form

        if (bindingResult.hasErrors()) {

            logger.debug(
                    "Booking form validation failed. Customer ID: {}",
                    customer.getId());

            return "customer/book-ride";
        }


        try {

            // Create Booking

            bookingService.createBooking(
                    bookingDTO,
                    customer.getEmail());


            // Success Message

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Ride booked successfully!");

            return "redirect:/customer/my-rides";

        } catch (BadRequestException e) {

            model.addAttribute(
                    "error",
                    e.getMessage());

            return "customer/book-ride";

        } catch (IllegalArgumentException e) {

            // Preserve existing route-service error handling

            model.addAttribute(
                    "error",
                    "Unable to calculate the route or create the booking. "
                    + "Please check your locations and try again.");

            logger.warn(
                    "Booking creation failed. Customer ID: {}",
                    customer.getId());

            return "customer/book-ride";
        }
    }


    /* =====================================
       MY RIDES WITH RATING AND REVIEW
    ===================================== */

    @GetMapping("/my-rides")
    public String myRides(
            Principal principal,
            Model model) {

        User customer =
                getAuthenticatedCustomer(principal);

        String email = customer.getEmail();


        // Get Customer Bookings

        List<Booking> bookings =
                bookingService.getCustomerBookings(email);


        // Get Customer Reviews

        List<Review> reviews =
                reviewService.getCustomerReviews(email);


        // Store Booking ID and Rating

        Map<Long, Integer> rideRatings =
                new HashMap<>();

        for (Review review : reviews) {

            rideRatings.put(
                    review.getBooking().getId(),
                    review.getRating());
        }


        // Send Data to Frontend

        model.addAttribute(
                "bookings",
                bookings);

        model.addAttribute(
                "rideRatings",
                rideRatings);

        return "customer/my-rides";
    }


    /* =====================================
       CANCEL RIDE
    ===================================== */

    @PostMapping("/cancel/{id}")
    public String cancelRide(

            @PathVariable("id") Long bookingId,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        User customer =
                getAuthenticatedCustomer(principal);

        try {

            if (bookingId == null || bookingId <= 0) {

                throw new BadRequestException(
                        "Invalid booking ID");
            }


            // Cancel Customer Booking

            bookingService.cancelBooking(
                    bookingId,
                    customer.getEmail());


            // Success Message

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Ride cancelled successfully!");

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/customer/my-rides";
    }


    /* =====================================
       AUTOMATIC FARE CALCULATION
    ===================================== */

    @GetMapping("/calculate-fare")
    @ResponseBody
    public BigDecimal calculateFare(

            @RequestParam("vehicleType")
            VehicleType vehicleType,

            @RequestParam("distance")
            double distance,

            Principal principal) {


        // Verify Customer Access

        try {

            getAuthenticatedCustomer(principal);

        } catch (UnauthorizedActionException |
                 ResourceNotFoundException e) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied");
        }


        // Validate Vehicle Type

        if (vehicleType == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select a valid vehicle type");
        }


        // Validate Distance

        if (!Double.isFinite(distance) ||
                distance < 0.1 ||
                distance > 1000) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Distance must be between 0.1 and 1000 km");
        }


        try {

            return fareService.calculateFare(
                    vehicleType,
                    distance);

        } catch (IllegalArgumentException e) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid fare calculation request");
        }
    }
}