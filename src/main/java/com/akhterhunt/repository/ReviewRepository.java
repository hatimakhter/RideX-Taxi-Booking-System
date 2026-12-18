package com.akhterhunt.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.akhterhunt.entity.Review;

public interface ReviewRepository
        extends JpaRepository<Review, Long> {


    // Prevent Duplicate Review

    boolean existsByBookingId(Long bookingId);


    // Find Review by Booking

    Optional<Review> findByBookingId(Long bookingId);


    // Customer Reviews

    List<Review> findByCustomerIdOrderByCreatedAtDesc(
            Long customerId);


    // Driver Reviews

    @Query("""
        SELECT r FROM Review r
        JOIN FETCH r.customer
        JOIN FETCH r.booking
        WHERE r.driver.id = :driverId
        ORDER BY r.createdAt DESC
        """)
    List<Review> findDriverReviews(
            @Param("driverId") Long driverId);


    // Total Driver Reviews

    long countByDriverId(Long driverId);


    // Average Driver Rating

    @Query("""
        SELECT AVG(r.rating)
        FROM Review r
        WHERE r.driver.id = :driverId
        """)
    Double calculateAverageRating(
            @Param("driverId") Long driverId);


    // Count Reviews by Rating

    long countByDriverIdAndRating(
            Long driverId,
            Integer rating);


    // Admin Reviews

    @Query("""
        SELECT r FROM Review r
        JOIN FETCH r.customer
        JOIN FETCH r.driver
        JOIN FETCH r.booking
        ORDER BY r.createdAt DESC
        """)
    List<Review> findAllReviewsForAdmin();


    // Overall Average Rating

    @Query("""
        SELECT AVG(r.rating)
        FROM Review r
        """)
    Double calculateOverallAverageRating();
}