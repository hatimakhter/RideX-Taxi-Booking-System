package com.akhterhunt.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.akhterhunt.dto.DriverProfileDTO;

import com.akhterhunt.entity.*;
import com.akhterhunt.enums.*;
import com.akhterhunt.repository.*;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.service.DriverService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('DRIVER')")
public class DriverServiceImpl implements DriverService {

    private static final Logger logger =
            LoggerFactory.getLogger(DriverServiceImpl.class);

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final DriverProfileRepository profileRepository;

    private static final List<BookingStatus> ACTIVE_STATUSES =
            List.of(
                BookingStatus.ACCEPTED,
                BookingStatus.IN_PROGRESS
            );


    /* =====================================
       FIND LOGGED-IN DRIVER
    ===================================== */

    private User getDriver(String email) {

        User driver = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Driver not found"));

        if (driver.getRole() != Role.DRIVER) {

            throw new UnauthorizedActionException(
                    "Only drivers can perform this action");
        }

        if (!driver.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return driver;
    }


    /* =====================================
       GET DRIVER PROFILE
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public Optional<DriverProfile> getProfile(String email) {

        User driver = getDriver(email);

        return profileRepository.findByUserId(driver.getId());
    }


    /* =====================================
       GET LOCKED DRIVER PROFILE
    ===================================== */

    private DriverProfile getLockedProfile(User driver) {

        return profileRepository
                .findByUserIdForUpdate(driver.getId())
                .orElseThrow(() ->
                    new BadRequestException(
                        "Complete your driver profile first"));
    }


    /* =====================================
       VALIDATE DRIVER PROFILE
    ===================================== */

    private void validateProfile(DriverProfileDTO dto) {

        if (dto == null) {

            throw new BadRequestException(
                    "Driver profile information is required");
        }

        if (dto.getLicenseNumber() == null ||
                dto.getLicenseNumber().isBlank()) {

            throw new BadRequestException(
                    "License number is required");
        }

        if (dto.getLicenseNumber().trim().length() > 30) {

            throw new BadRequestException(
                    "License number cannot exceed 30 characters");
        }

        if (dto.getVehicleNumber() == null ||
                dto.getVehicleNumber().isBlank()) {

            throw new BadRequestException(
                    "Vehicle number is required");
        }

        if (dto.getVehicleNumber().trim().length() > 20) {

            throw new BadRequestException(
                    "Vehicle number cannot exceed 20 characters");
        }

        if (dto.getVehicleModel() == null ||
                dto.getVehicleModel().isBlank()) {

            throw new BadRequestException(
                    "Vehicle model is required");
        }

        if (dto.getVehicleModel().trim().length() > 100) {

            throw new BadRequestException(
                    "Vehicle model cannot exceed 100 characters");
        }

        if (dto.getVehicleType() == null) {

            throw new BadRequestException(
                    "Please select a vehicle type");
        }
    }


    /* =====================================
       SAVE DRIVER PROFILE
    ===================================== */

    @Override
    @Transactional
    public void saveProfile(
            DriverProfileDTO dto, String email) {

        User driver = getDriver(email);

        validateProfile(dto);

        DriverProfile profile = profileRepository
                .findByUserIdForUpdate(driver.getId())
                .orElseGet(DriverProfile::new);


        // Prevent Profile Update During Active Ride

        if (bookingRepository.existsByDriverIdAndStatusIn(
                driver.getId(), ACTIVE_STATUSES)) {

            throw new BadRequestException(
                    "Cannot update profile during an active ride");
        }


        // Normalize License and Vehicle Number

        String license = dto.getLicenseNumber()
                .trim().toUpperCase(Locale.ROOT);

        String vehicle = dto.getVehicleNumber()
                .trim().toUpperCase(Locale.ROOT);

        if (license.length() > 30 || vehicle.length() > 20) {

            throw new BadRequestException(
                    "License or vehicle number is too long");
        }


        // Check Duplicate License Number

        if (profileRepository.existsByLicenseNumberAndUserIdNot(
                license, driver.getId())) {

            throw new BadRequestException(
                    "License number already registered");
        }


        // Check Duplicate Vehicle Number

        if (profileRepository.existsByVehicleNumberAndUserIdNot(
                vehicle, driver.getId())) {

            throw new BadRequestException(
                    "Vehicle number already registered");
        }


        // Update Driver Profile

        profile.setUser(driver);
        profile.setLicenseNumber(license);
        profile.setVehicleNumber(vehicle);
        profile.setVehicleModel(dto.getVehicleModel().trim());
        profile.setVehicleType(dto.getVehicleType());
        profile.setAvailable(false);

        profileRepository.save(profile);

        logger.info(
                "Driver profile saved. Driver ID: {}",
                driver.getId());
    }


    /* =====================================
       UPDATE DRIVER AVAILABILITY
    ===================================== */

    @Override
    @Transactional
    public void updateAvailability(
            boolean available, String email) {

        User driver = getDriver(email);

        DriverProfile profile = getLockedProfile(driver);

        if (bookingRepository.existsByDriverIdAndStatusIn(
                driver.getId(), ACTIVE_STATUSES)) {

            throw new BadRequestException(
                    "Complete your active ride first");
        }

        profile.setAvailable(available);

        profileRepository.save(profile);

        logger.info(
                "Driver availability updated. Driver ID: {}, Available: {}",
                driver.getId(),
                available);
    }


    /* =====================================
       GET AVAILABLE RIDES
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getAvailableRides(String email) {

        User driver = getDriver(email);

        Optional<DriverProfile> profile =
                profileRepository.findByUserId(driver.getId());

        if (profile.isEmpty() || !profile.get().isAvailable()) {

            return List.of();
        }

        if (bookingRepository.existsByDriverIdAndStatusIn(
                driver.getId(), ACTIVE_STATUSES)) {

            return List.of();
        }

        return bookingRepository
            .findByStatusAndVehicleTypeAndDriverIsNullOrderByBookingTimeAsc(
                    BookingStatus.PENDING,
                    profile.get().getVehicleType());
    }


    /* =====================================
       GET DRIVER RIDE HISTORY
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getDriverRides(String email) {

        User driver = getDriver(email);

        return bookingRepository
                .findByDriverIdOrderByBookingTimeDesc(
                        driver.getId());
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
       ACCEPT RIDE
    ===================================== */

    @Override
    @Transactional
    public void acceptRide(Long bookingId, String email) {

        validateBookingId(bookingId);

        User driver = getDriver(email);

        DriverProfile profile = getLockedProfile(driver);


        // Check Driver Availability

        if (!profile.isAvailable()) {

            throw new BadRequestException(
                    "You are currently offline");
        }


        // Prevent Multiple Active Rides

        if (bookingRepository.existsByDriverIdAndStatusIn(
                driver.getId(), ACTIVE_STATUSES)) {

            throw new BadRequestException(
                    "You already have an active ride");
        }


        // Lock Booking Record

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));


        // Verify Booking Status

        if (booking.getStatus() != BookingStatus.PENDING
                || booking.getDriver() != null) {

            throw new BadRequestException(
                    "Ride is no longer available");
        }


        // Verify Vehicle Type

        if (booking.getVehicleType() != profile.getVehicleType()) {

            throw new BadRequestException(
                    "Vehicle type does not match");
        }


        // Assign Driver

        booking.setDriver(driver);
        booking.setStatus(BookingStatus.ACCEPTED);

        profile.setAvailable(false);

        bookingRepository.save(booking);
        profileRepository.save(profile);

        logger.info(
                "Ride accepted. Booking ID: {}, Driver ID: {}",
                bookingId,
                driver.getId());
    }


    /* =====================================
       VERIFY ASSIGNED DRIVER
    ===================================== */

    private Booking getAssignedBooking(
            Long bookingId, User driver) {

        validateBookingId(bookingId);

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));


        // Verify Ride Ownership

        if (booking.getDriver() == null ||
                !booking.getDriver().getId().equals(driver.getId())) {

            throw new UnauthorizedActionException(
                    "This ride is not assigned to you");
        }

        return booking;
    }


    /* =====================================
       START RIDE
    ===================================== */

    @Override
    @Transactional
    public void startRide(Long bookingId, String email) {

        User driver = getDriver(email);

        getLockedProfile(driver);

        Booking booking = getAssignedBooking(
                bookingId, driver);


        // Validate Ride Status

        if (booking.getStatus() != BookingStatus.ACCEPTED) {

            throw new BadRequestException(
                    "Only accepted rides can be started");
        }


        // Start Ride

        booking.setStatus(BookingStatus.IN_PROGRESS);
        booking.setStartTime(LocalDateTime.now());

        bookingRepository.save(booking);

        logger.info(
                "Ride started. Booking ID: {}, Driver ID: {}",
                bookingId,
                driver.getId());
    }


    /* =====================================
       COMPLETE RIDE
    ===================================== */

    @Override
    @Transactional
    public void completeRide(Long bookingId, String email) {

        User driver = getDriver(email);

        DriverProfile profile = getLockedProfile(driver);

        Booking booking = getAssignedBooking(
                bookingId, driver);


        // Validate Ride Status

        if (booking.getStatus() != BookingStatus.IN_PROGRESS) {

            throw new BadRequestException(
                    "Ride must be started first");
        }

        if (booking.getStartTime() == null) {

            throw new BadRequestException(
                    "Ride start time is missing");
        }

        LocalDateTime completionTime = LocalDateTime.now();

        if (completionTime.isBefore(booking.getStartTime())) {

            throw new BadRequestException(
                    "Invalid ride completion time");
        }


        // Complete Ride

        booking.setStatus(BookingStatus.COMPLETED);
        booking.setCompletionTime(completionTime);


        // Make Driver Available Again

        profile.setAvailable(true);

        bookingRepository.save(booking);
        profileRepository.save(profile);

        logger.info(
                "Ride completed. Booking ID: {}, Driver ID: {}",
                bookingId,
                driver.getId());
    }
}