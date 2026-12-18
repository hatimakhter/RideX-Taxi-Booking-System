package com.akhterhunt.service;

import java.util.List;

import com.akhterhunt.dto.BookingDTO;
import com.akhterhunt.entity.Booking;

public interface BookingService {

    Booking createBooking(
            BookingDTO dto, String email);

    List<Booking> getCustomerBookings(
            String email);

    void cancelBooking(
            Long bookingId, String email);
}