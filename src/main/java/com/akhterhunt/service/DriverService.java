package com.akhterhunt.service;

import java.util.List;
import java.util.Optional;

import com.akhterhunt.dto.DriverProfileDTO;
import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.DriverProfile;

public interface DriverService {

    Optional<DriverProfile> getProfile(String email);

    void saveProfile(DriverProfileDTO dto, String email);

    void updateAvailability(boolean available, String email);

    List<Booking> getAvailableRides(String email);

    List<Booking> getDriverRides(String email);

    void acceptRide(Long bookingId, String email);

    void startRide(Long bookingId, String email);

    void completeRide(Long bookingId, String email);
}