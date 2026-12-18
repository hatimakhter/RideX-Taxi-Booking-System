package com.akhterhunt.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.VehicleType;

@Repository
public interface BookingRepository
        extends JpaRepository<Booking, Long> {


    // ==============================
    // CUSTOMER BOOKING METHODS
    // ==============================

    // Get Customer Booking History

    List<Booking> findByCustomerIdOrderByBookingTimeDesc(
            Long customerId);


    // ==============================
    // DRIVER BOOKING METHODS
    // ==============================

    // Get Driver Booking History

    List<Booking> findByDriverIdOrderByBookingTimeDesc(
            Long driverId);


    // Get Bookings According to Status

    List<Booking> findByStatus(
            BookingStatus status);


    // Get Available Rides According to Vehicle Type

    List<Booking>
        findByStatusAndVehicleTypeAndDriverIsNullOrderByBookingTimeAsc(
            BookingStatus status,
            VehicleType vehicleType);


    // Check Whether Driver Has an Active Ride

    boolean existsByDriverIdAndStatusIn(
            Long driverId,
            Collection<BookingStatus> statuses);


    // ==============================
    // DATABASE LOCKING
    // ==============================

    // Prevent Multiple Drivers Accepting Same Ride

    @Query(value = """
            SELECT * FROM bookings
            WHERE id = :id
            FOR UPDATE
            """, nativeQuery = true)
    Optional<Booking> findByIdForUpdate(
            @Param("id") Long id);


    // ==============================
    // ADMIN DASHBOARD METHODS
    // ==============================

    // Count Bookings According to Status

    long countByStatus(
            BookingStatus status);


    // Get All Bookings With Customer and Driver Details

    @Query("""
            SELECT b FROM Booking b
            JOIN FETCH b.customer
            LEFT JOIN FETCH b.driver
            ORDER BY b.bookingTime DESC
            """)
    List<Booking> findAllBookingsForAdmin();


    // Calculate Total Fare According to Status

    @Query("""
            SELECT SUM(b.fare)
            FROM Booking b
            WHERE b.status = :status
            """)
    BigDecimal calculateTotalFare(
            @Param("status") BookingStatus status);

}