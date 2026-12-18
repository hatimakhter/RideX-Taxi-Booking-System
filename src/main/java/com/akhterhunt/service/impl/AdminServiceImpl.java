package com.akhterhunt.service.impl;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Optional;
import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.akhterhunt.entity.*;
import com.akhterhunt.enums.*;
import com.akhterhunt.repository.*;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.service.AdminService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminServiceImpl implements AdminService {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminServiceImpl.class);

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final DriverProfileRepository profileRepository;
    

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(
                BookingStatus.ACCEPTED,
                BookingStatus.IN_PROGRESS
            );


    /* =====================================
       VERIFY ADMIN ACCESS
    ===================================== */

    private User verifyAdminAccess() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        User admin = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                    new UnauthorizedActionException(
                            "Access denied"));

        if (admin.getRole() != Role.ADMIN) {

            throw new UnauthorizedActionException(
                    "Only administrators can perform this action");
        }

        if (!admin.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return admin;
    }


    /* =====================================
       VALIDATE USER ID
    ===================================== */

    private void validateUserId(Long userId) {

        if (userId == null || userId <= 0) {

            throw new BadRequestException(
                    "Invalid user ID");
        }
    }


    /* =====================================
       GET USER BY ID
    ===================================== */

    private User getUserById(Long userId) {

        validateUserId(userId);

        return userRepository.findById(userId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "User not found"));
    }


    /* =====================================
       DASHBOARD STATISTICS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {

        verifyAdminAccess();

        Map<String, Object> stats = new HashMap<>();


        // Total Customers

        stats.put("totalCustomers",
                userRepository.countByRole(
                        Role.CUSTOMER));


        // Total Drivers

        stats.put("totalDrivers",
                userRepository.countByRole(
                        Role.DRIVER));


        // Enabled Drivers

        stats.put("activeDrivers",
                userRepository.countByRoleAndEnabledTrue(
                        Role.DRIVER));


        // Total Bookings

        stats.put("totalBookings",
                bookingRepository.count());


        // Pending Rides

        stats.put("pendingRides",
                bookingRepository.countByStatus(
                        BookingStatus.PENDING));


        // Accepted Rides

        stats.put("acceptedRides",
                bookingRepository.countByStatus(
                        BookingStatus.ACCEPTED));


        // In Progress Rides

        stats.put("inProgressRides",
                bookingRepository.countByStatus(
                        BookingStatus.IN_PROGRESS));


        // Completed Rides

        stats.put("completedRides",
                bookingRepository.countByStatus(
                        BookingStatus.COMPLETED));


        // Cancelled Rides

        stats.put("cancelledRides",
                bookingRepository.countByStatus(
                        BookingStatus.CANCELLED));


        // Total Completed Ride Fare

        BigDecimal totalFare =
                bookingRepository.calculateTotalFare(
                        BookingStatus.COMPLETED);

        stats.put("totalFare",
                totalFare == null
                        ? BigDecimal.ZERO
                        : totalFare);

        return stats;
    }


    /* =====================================
       GET ALL CUSTOMERS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllCustomers() {

        verifyAdminAccess();

        return userRepository
                .findByRoleOrderByIdDesc(
                        Role.CUSTOMER);
    }


    /* =====================================
       GET ALL DRIVERS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllDrivers() {

        verifyAdminAccess();

        return userRepository
                .findByRoleOrderByIdDesc(
                        Role.DRIVER);
    }


    /* =====================================
       GET ALL BOOKINGS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getAllBookings() {

        verifyAdminAccess();

        return bookingRepository
                .findAllBookingsForAdmin();
    }


    /* =====================================
       GET DRIVER PROFILE
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public Optional<DriverProfile> getDriverProfile(
            Long userId) {

        verifyAdminAccess();

        User driver = getUserById(userId);

        if (driver.getRole() != Role.DRIVER) {

            throw new BadRequestException(
                    "Selected user is not a driver");
        }

        return profileRepository
                .findByUserId(driver.getId());
    }


    /* =====================================
       ENABLE / DISABLE USER
    ===================================== */

    @Override
    @Transactional
    public void updateUserStatus(
            Long userId, boolean enabled) {

        User admin = verifyAdminAccess();

        User user = getUserById(userId);


        // Prevent Admin Account Modification

        if (user.getRole() == Role.ADMIN) {

            throw new UnauthorizedActionException(
                    "Admin account cannot be modified");
        }


        // Allow Only Customer and Driver Management

        if (user.getRole() != Role.CUSTOMER &&
                user.getRole() != Role.DRIVER) {

            throw new BadRequestException(
                    "Invalid user role");
        }


        // Disable Driver Account

        if (!enabled && user.getRole() == Role.DRIVER) {

            Optional<DriverProfile> profile =
                    profileRepository
                        .findByUserIdForUpdate(userId);


            // Prevent Disabling Driver During Active Ride

            boolean activeRide =
                    bookingRepository
                        .existsByDriverIdAndStatusIn(
                            userId,
                            ACTIVE_STATUSES);

            if (activeRide) {

                throw new BadRequestException(
                        "Driver has an active ride. "
                        + "Complete the ride before disabling the account");
            }


            // Set Driver Offline

            profile.ifPresent(driverProfile -> {

                driverProfile.setAvailable(false);

                profileRepository.save(driverProfile);
            });
        }


        // Update Account Status

        user.setEnabled(enabled);

        userRepository.save(user);


        // Log Admin Activity

        logger.info(
                "User status updated. Admin ID: {}, "
                + "User ID: {}, Role: {}, Enabled: {}",
                admin.getId(),
                user.getId(),
                user.getRole(),
                enabled);
    }
}