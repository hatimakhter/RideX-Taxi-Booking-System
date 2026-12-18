package com.akhterhunt.controller;

import java.security.Principal;
import java.math.BigDecimal;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.akhterhunt.dto.DriverProfileDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.User;
import com.akhterhunt.entity.Payment;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.VehicleType;
import com.akhterhunt.enums.PaymentMethod;
import com.akhterhunt.enums.PaymentStatus;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.UserRepository;
import com.akhterhunt.repository.PaymentRepository;

import com.akhterhunt.service.DriverService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/driver")
@RequiredArgsConstructor
public class DriverController {

    private static final Logger logger =
            LoggerFactory.getLogger(DriverController.class);

    private final DriverService driverService;

    private final UserRepository userRepository;

    private final PaymentRepository paymentRepository;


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
       VALIDATE BOOKING ID
    ===================================== */

    private void validateBookingId(Long bookingId) {

        if (bookingId == null || bookingId <= 0) {

            throw new BadRequestException(
                    "Invalid booking ID");
        }
    }


    /* =====================================
       DRIVER DASHBOARD
    ===================================== */

    @GetMapping("/dashboard")
    public String dashboard(
            Principal principal,
            Model model) {

        User driver =
                getAuthenticatedDriver(principal);

        String email = driver.getEmail();


        // Get Driver Rides

        List<Booking> rides =
                driverService.getDriverRides(email);


        // Get Available Rides

        List<Booking> availableRides =
                driverService.getAvailableRides(email);


        // Completed Rides

        long completedRides = rides.stream()
                .filter(ride ->
                    ride.getStatus() ==
                        BookingStatus.COMPLETED)
                .count();


        // Active Rides

        long activeRides = rides.stream()
                .filter(ride ->
                    ride.getStatus() ==
                        BookingStatus.ACCEPTED ||

                    ride.getStatus() ==
                        BookingStatus.IN_PROGRESS)
                .count();


        // Calculate Earnings From Paid Rides Only

        BigDecimal totalEarnings = rides.stream()

                .filter(ride ->
                    ride.getStatus() ==
                        BookingStatus.COMPLETED)

                .filter(ride ->
                    paymentRepository
                        .existsByBookingIdAndStatus(
                            ride.getId(),
                            PaymentStatus.PAID))

                .map(Booking::getFare)

                .reduce(
                    BigDecimal.ZERO,
                    BigDecimal::add);


        // Dashboard Attributes

        model.addAttribute(
                "driverName",
                driver.getName());

        model.addAttribute(
                "profile",
                driverService
                    .getProfile(email)
                    .orElse(null));

        model.addAttribute(
                "availableRides",
                availableRides.size());

        model.addAttribute(
                "activeRides",
                activeRides);

        model.addAttribute(
                "completedRides",
                completedRides);

        model.addAttribute(
                "totalEarnings",
                totalEarnings);

        model.addAttribute(
                "bookings",
                rides.stream()
                    .limit(5)
                    .toList());

        return "driver/dashboard";
    }


    /* =====================================
       DRIVER PROFILE FORM
    ===================================== */

    @GetMapping("/profile")
    public String showProfile(
            Principal principal,
            Model model) {

        User driver =
                getAuthenticatedDriver(principal);

        DriverProfileDTO dto =
                new DriverProfileDTO();


        // Load Existing Driver Profile

        driverService
                .getProfile(driver.getEmail())
                .ifPresent(profile -> {

                    dto.setLicenseNumber(
                            profile.getLicenseNumber());

                    dto.setVehicleNumber(
                            profile.getVehicleNumber());

                    dto.setVehicleModel(
                            profile.getVehicleModel());

                    dto.setVehicleType(
                            profile.getVehicleType());
                });


        model.addAttribute(
                "driverProfile",
                dto);

        model.addAttribute(
                "vehicleTypes",
                VehicleType.values());

        return "driver/profile";
    }


    /* =====================================
       SAVE DRIVER PROFILE
    ===================================== */

    @PostMapping("/profile")
    public String saveProfile(

            @Valid @ModelAttribute("driverProfile")
            DriverProfileDTO dto,

            BindingResult result,

            Principal principal,

            Model model,

            RedirectAttributes redirectAttributes) {

        User driver =
                getAuthenticatedDriver(principal);


        // Vehicle Types Required For Form Rendering

        model.addAttribute(
                "vehicleTypes",
                VehicleType.values());


        // Validate Profile Form

        if (result.hasErrors()) {

            logger.debug(
                    "Driver profile validation failed. Driver ID: {}",
                    driver.getId());

            return "driver/profile";
        }


        try {

            driverService.saveProfile(
                    dto,
                    driver.getEmail());

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Profile saved successfully");

            return "redirect:/driver/dashboard";

        } catch (BadRequestException e) {

            model.addAttribute(
                    "error",
                    e.getMessage());

            return "driver/profile";
        }
    }


    /* =====================================
       DRIVER ONLINE / OFFLINE
    ===================================== */

    @PostMapping("/availability")
    public String availability(

            @RequestParam("available")
            boolean available,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        User driver =
                getAuthenticatedDriver(principal);

        try {

            driverService.updateAvailability(
                    available,
                    driver.getEmail());

            redirectAttributes.addFlashAttribute(
                    "success",
                    available
                        ? "You are now online"
                        : "You are now offline");

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/driver/dashboard";
    }


    /* =====================================
       AVAILABLE RIDES
    ===================================== */

    @GetMapping("/available-rides")
    public String availableRides(
            Principal principal,
            Model model) {

        User driver =
                getAuthenticatedDriver(principal);

        List<Booking> bookings =
                driverService.getAvailableRides(
                        driver.getEmail());

        model.addAttribute(
                "bookings",
                bookings);

        return "driver/available-rides";
    }


    /* =====================================
       ACCEPT RIDE
    ===================================== */

    @PostMapping("/accept/{id}")
    public String acceptRide(

            @PathVariable("id")
            Long id,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        User driver =
                getAuthenticatedDriver(principal);

        try {

            validateBookingId(id);

            driverService.acceptRide(
                    id,
                    driver.getEmail());

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Ride accepted successfully");

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/driver/my-rides";
    }


    /* =====================================
       DRIVER RIDE HISTORY WITH PAYMENT STATUS
    ===================================== */

    @GetMapping("/my-rides")
    public String myRides(
            Principal principal,
            Model model) {

        User driver =
                getAuthenticatedDriver(principal);

        List<Booking> bookings =
                driverService.getDriverRides(
                        driver.getEmail());


        // Payment Status Maps

        Map<Long, Boolean> cashPending =
                new HashMap<>();

        Map<Long, Boolean> paidPayments =
                new HashMap<>();

        Map<Long, Boolean> onlinePending =
                new HashMap<>();


        // Process Payment Status For Each Ride

        for (Booking ride : bookings) {

            Long bookingId = ride.getId();


            // Payments Are Only Applicable To Completed Rides

            if (ride.getStatus() !=
                    BookingStatus.COMPLETED) {

                cashPending.put(
                        bookingId, false);

                paidPayments.put(
                        bookingId, false);

                onlinePending.put(
                        bookingId, false);

                continue;
            }


            // Fetch Ride Payments

            List<Payment> payments =
                    paymentRepository
                        .findByBookingIdOrderByCreatedAtDesc(
                                bookingId);


            // Check Successful Payment

            boolean paid = payments.stream()

                    .anyMatch(payment ->
                        payment.getStatus() ==
                            PaymentStatus.PAID);


            // Check Pending Cash Payment

            boolean pendingCash = payments.stream()

                    .anyMatch(payment ->

                        payment.getPaymentMethod() ==
                            PaymentMethod.CASH

                        &&

                        payment.getStatus() ==
                            PaymentStatus.PENDING);


            // Check Pending Online Payment

            boolean pendingOnline = payments.stream()

                    .anyMatch(payment ->

                        payment.getPaymentMethod() ==
                            PaymentMethod.ONLINE

                        &&

                        payment.getStatus() ==
                            PaymentStatus.PENDING);


            // Paid Status Takes Priority

            cashPending.put(
                    bookingId,
                    pendingCash && !paid);

            paidPayments.put(
                    bookingId,
                    paid);

            onlinePending.put(
                    bookingId,
                    pendingOnline && !paid);
        }


        // Send Ride And Payment Data To Frontend

        model.addAttribute(
                "bookings",
                bookings);

        model.addAttribute(
                "cashPending",
                cashPending);

        model.addAttribute(
                "paidPayments",
                paidPayments);

        model.addAttribute(
                "onlinePending",
                onlinePending);

        return "driver/my-rides";
    }


    /* =====================================
       START RIDE
    ===================================== */

    @PostMapping("/start/{id}")
    public String startRide(

            @PathVariable("id")
            Long id,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        User driver =
                getAuthenticatedDriver(principal);

        try {

            validateBookingId(id);

            driverService.startRide(
                    id,
                    driver.getEmail());

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Ride started successfully");

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/driver/my-rides";
    }


    /* =====================================
       COMPLETE RIDE
    ===================================== */

    @PostMapping("/complete/{id}")
    public String completeRide(

            @PathVariable("id")
            Long id,

            Principal principal,

            RedirectAttributes redirectAttributes) {

        User driver =
                getAuthenticatedDriver(principal);

        try {

            validateBookingId(id);

            driverService.completeRide(
                    id,
                    driver.getEmail());

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Ride completed successfully");

        } catch (BadRequestException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage());
        }

        return "redirect:/driver/my-rides";
    }

}