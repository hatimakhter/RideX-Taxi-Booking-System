package com.akhterhunt.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;

import com.akhterhunt.dto.BookingDTO;
import com.akhterhunt.dto.RouteDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.BookingRepository;
import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.BookingService;
import com.akhterhunt.service.FareService;
import com.akhterhunt.service.MapService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('CUSTOMER')")
public class BookingServiceImpl implements BookingService {

    private static final Logger logger =
            LoggerFactory.getLogger(BookingServiceImpl.class);

    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final FareService fareService;
    private final MapService mapService;


    /* =====================================
       FIND LOGGED-IN CUSTOMER
    ===================================== */

    private User getCustomer(String email) {

        User customer = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {

            throw new UnauthorizedActionException(
                    "Only customers can book rides");
        }

        if (!customer.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return customer;
    }


    /* =====================================
       CREATE BOOKING
    ===================================== */

    @Override
    @Transactional
    public Booking createBooking(
            BookingDTO dto, String email) {

        User customer = getCustomer(email);

        if (dto == null) {

            throw new BadRequestException(
                    "Booking information is required");
        }


        // Validate Pickup Location

        if (dto.getPickupLocation() == null ||
                dto.getPickupLocation().isBlank()) {

            throw new BadRequestException(
                    "Pickup location is required");
        }


        // Validate Drop Location

        if (dto.getDropLocation() == null ||
                dto.getDropLocation().isBlank()) {

            throw new BadRequestException(
                    "Drop location is required");
        }


        String pickupLocation =
                dto.getPickupLocation().trim();

        String dropLocation =
                dto.getDropLocation().trim();


        // Validate Location Length

        if (pickupLocation.length() > 255 ||
                dropLocation.length() > 255) {

            throw new BadRequestException(
                    "Location cannot exceed 255 characters");
        }


        // Prevent Same Pickup and Drop

        if (pickupLocation.equalsIgnoreCase(dropLocation)) {

            throw new BadRequestException(
                    "Pickup and drop locations cannot be same");
        }


        // Validate Vehicle Type

        if (dto.getVehicleType() == null) {

            throw new BadRequestException(
                    "Please select a vehicle type");
        }


        // Validate Coordinates

        validateCoordinates(
                dto.getPickupLat(),
                dto.getPickupLng());

        validateCoordinates(
                dto.getDropLat(),
                dto.getDropLng());


        // Calculate Actual Road Distance

        RouteDTO route;

        try {

            route = mapService.calculateRoute(
                    dto.getPickupLat(),
                    dto.getPickupLng(),
                    dto.getDropLat(),
                    dto.getDropLng());

        } catch (RestClientException e) {

            logger.warn("Route service request failed: {}",
                    e.getClass().getSimpleName());

            throw new IllegalArgumentException(
                    "Route service unavailable. Please try again.");
        }


        // Validate Route Response

        if (route == null) {

            throw new IllegalArgumentException(
                    "Unable to calculate route. Please try again.");
        }


        // Validate Calculated Distance

        double distance = route.getDistance();

        if (!Double.isFinite(distance) ||
                distance < 0.1 ||
                distance > 1000) {

            throw new BadRequestException(
                    "Ride distance must be between 0.1 and 1000 km");
        }


        // Validate Estimated Duration

        double duration = route.getDuration();

        if (!Double.isFinite(duration) || duration < 0) {

            throw new IllegalArgumentException(
                    "Unable to calculate estimated ride duration");
        }


        // Create Booking Object

        Booking booking = new Booking();

        booking.setCustomer(customer);

        booking.setPickupLocation(pickupLocation);

        booking.setDropLocation(dropLocation);

        booking.setVehicleType(dto.getVehicleType());


        // Save Location Coordinates

        booking.setPickupLat(dto.getPickupLat());

        booking.setPickupLng(dto.getPickupLng());

        booking.setDropLat(dto.getDropLat());

        booking.setDropLng(dto.getDropLng());


        // Save Distance and Duration

        booking.setDistance(distance);

        booking.setEstimatedDuration(duration);


        // Calculate Fare on Server Side

        booking.setFare(
                fareService.calculateFare(
                        dto.getVehicleType(),
                        distance));


        // Set Initial Booking Status

        booking.setStatus(BookingStatus.PENDING);


        // Save Booking

        Booking savedBooking =
                bookingRepository.save(booking);


        logger.info(
                "Booking created. Booking ID: {}, Customer ID: {}",
                savedBooking.getId(),
                customer.getId());


        return savedBooking;
    }


    /* =====================================
       VALIDATE LOCATION COORDINATES
    ===================================== */

    private void validateCoordinates(
            Double latitude,
            Double longitude) {

        if (latitude == null || longitude == null) {

            throw new BadRequestException(
                    "Please select pickup and drop locations");
        }

        if (!Double.isFinite(latitude) ||
                !Double.isFinite(longitude)) {

            throw new BadRequestException(
                    "Invalid location coordinates");
        }

        if (latitude < -90 || latitude > 90 ||
                longitude < -180 || longitude > 180) {

            throw new BadRequestException(
                    "Location coordinates are out of range");
        }
    }


    /* =====================================
       CUSTOMER BOOKING HISTORY
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<Booking> getCustomerBookings(String email) {

        User customer = getCustomer(email);

        return bookingRepository
                .findByCustomerIdOrderByBookingTimeDesc(
                        customer.getId());
    }


    /* =====================================
       CANCEL BOOKING
    ===================================== */

    @Override
    @Transactional
    public void cancelBooking(
            Long bookingId, String email) {

        User customer = getCustomer(email);


        // Validate Booking ID

        if (bookingId == null || bookingId <= 0) {

            throw new BadRequestException(
                    "Invalid booking ID");
        }


        // Lock Booking Record

        Booking booking = bookingRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));


        // Verify Booking Ownership

        if (!booking.getCustomer().getId()
                .equals(customer.getId())) {

            throw new UnauthorizedActionException(
                    "You are not authorized to cancel this booking");
        }


        // Validate Booking Status

        if (booking.getStatus() != BookingStatus.PENDING) {

            throw new BadRequestException(
                    "Only pending bookings can be cancelled");
        }


        // Update Booking Status

        booking.setStatus(BookingStatus.CANCELLED);

        bookingRepository.save(booking);


        logger.info(
                "Booking cancelled. Booking ID: {}, Customer ID: {}",
                bookingId,
                customer.getId());
    }
}