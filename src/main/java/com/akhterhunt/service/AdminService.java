package com.akhterhunt.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.User;
import com.akhterhunt.entity.DriverProfile;

public interface AdminService {

    Map<String, Object> getDashboardStats();

    List<User> getAllCustomers();

    List<User> getAllDrivers();

    List<Booking> getAllBookings();

    Optional<DriverProfile> getDriverProfile(Long userId);

    void updateUserStatus(Long userId, boolean enabled);
}