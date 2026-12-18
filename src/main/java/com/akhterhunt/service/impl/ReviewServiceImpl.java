package com.akhterhunt.service.impl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.akhterhunt.dto.ReviewDTO;

import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Review;
import com.akhterhunt.entity.User;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.Role;

import com.akhterhunt.exception.BadRequestException;
import com.akhterhunt.exception.ResourceNotFoundException;
import com.akhterhunt.exception.UnauthorizedActionException;

import com.akhterhunt.repository.BookingRepository;
import com.akhterhunt.repository.ReviewRepository;
import com.akhterhunt.repository.UserRepository;

import com.akhterhunt.service.ReviewService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private static final Logger logger =
            LoggerFactory.getLogger(ReviewServiceImpl.class);

    private final ReviewRepository reviewRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;


    /* =====================================
       GET AUTHENTICATED USER
    ===================================== */

    private User getUser(String email, Role role) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "User not found"));

        if (user.getRole() != role) {

            throw new UnauthorizedActionException(
                    "Access denied");
        }

        if (!user.isEnabled()) {

            throw new UnauthorizedActionException(
                    "Your account is disabled");
        }

        return user;
    }


    /* =====================================
       VERIFY ADMIN ACCESS
    ===================================== */

    private void verifyAdminAccess() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new UnauthorizedActionException(
                    "Authentication required");
        }

        getUser(authentication.getName(), Role.ADMIN);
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
       VALIDATE BOOKING FOR REVIEW
    ===================================== */

    private void validateBooking(
            Booking booking, User customer) {

        // Verify Booking Ownership

        if (!booking.getCustomer().getId()
                .equals(customer.getId())) {

            throw new UnauthorizedActionException(
                    "You cannot review this booking");
        }


        // Verify Ride Status

        if (booking.getStatus() != BookingStatus.COMPLETED) {

            throw new BadRequestException(
                    "Only completed rides can be reviewed");
        }


        // Verify Assigned Driver

        if (booking.getDriver() == null) {

            throw new BadRequestException(
                    "No driver assigned to this booking");
        }


        // Prevent Duplicate Review

        if (reviewRepository.existsByBookingId(
                booking.getId())) {

            throw new BadRequestException(
                    "You have already reviewed this ride");
        }
    }


    /* =====================================
       VALIDATE REVIEW INFORMATION
    ===================================== */

    private void validateReview(ReviewDTO dto) {

        if (dto == null) {

            throw new BadRequestException(
                    "Review information is required");
        }

        validateBookingId(dto.getBookingId());


        // Validate Rating

        if (dto.getRating() == null ||
                dto.getRating() < 1 ||
                dto.getRating() > 5) {

            throw new BadRequestException(
                    "Rating must be between 1 and 5");
        }


        // Validate Feedback Length

        if (dto.getComment() != null &&
                dto.getComment().length() > 1000) {

            throw new BadRequestException(
                    "Feedback cannot exceed 1000 characters");
        }
    }


    /* =====================================
       GET BOOKING FOR REVIEW PAGE
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public Booking getReviewableBooking(
            Long bookingId, String email) {

        validateBookingId(bookingId);

        User customer = getUser(email, Role.CUSTOMER);

        Booking booking = bookingRepository
                .findById(bookingId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));

        validateBooking(booking, customer);


        // Initialize Driver Details for Thymeleaf

        booking.getDriver().getName();

        return booking;
    }


    /* =====================================
       SUBMIT REVIEW
    ===================================== */

    @Override
    @Transactional
    public Review submitReview(
            ReviewDTO dto, String email) {

        User customer = getUser(email, Role.CUSTOMER);

        validateReview(dto);


        // Lock Booking Record

        Booking booking = bookingRepository
                .findByIdForUpdate(dto.getBookingId())
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                            "Booking not found"));


        // Verify Booking and Prevent Duplicate Review

        validateBooking(booking, customer);


        // Normalize Feedback

        String comment = dto.getComment() == null
                ? ""
                : dto.getComment().trim();


        // Create Review Object

        Review review = new Review();

        review.setBooking(booking);

        review.setCustomer(customer);

        review.setDriver(booking.getDriver());

        review.setRating(dto.getRating());

        review.setComment(comment);


        // Save Review Into Database

        Review savedReview =
                reviewRepository.save(review);


        logger.info(
                "Review submitted. Review ID: {}, "
                + "Booking ID: {}, Customer ID: {}, Rating: {}",
                savedReview.getId(),
                booking.getId(),
                customer.getId(),
                savedReview.getRating());

        return savedReview;
    }


    /* =====================================
       CUSTOMER REVIEWS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<Review> getCustomerReviews(String email) {

        User customer = getUser(email, Role.CUSTOMER);

        return reviewRepository
                .findByCustomerIdOrderByCreatedAtDesc(
                        customer.getId());
    }


    /* =====================================
       DRIVER REVIEWS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<Review> getDriverReviews(String email) {

        User driver = getUser(email, Role.DRIVER);

        return reviewRepository.findDriverReviews(
                driver.getId());
    }


    /* =====================================
       DRIVER RATING STATISTICS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDriverRatingStats(
            String email) {

        User driver = getUser(email, Role.DRIVER);

        Long driverId = driver.getId();


        // Calculate Total Reviews

        long totalReviews =
                reviewRepository.countByDriverId(driverId);


        // Calculate Average Rating

        Double averageRating =
                reviewRepository.calculateAverageRating(
                        driverId);


        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("driverName", driver.getName());

        stats.put("totalReviews", totalReviews);

        stats.put("averageRating",
                averageRating == null
                        ? 0.0
                        : averageRating);


        // Calculate Rating Distribution

        for (int star = 1; star <= 5; star++) {

            long count =
                    reviewRepository.countByDriverIdAndRating(
                            driverId, star);

            double percentage = totalReviews == 0
                    ? 0.0
                    : (count * 100.0) / totalReviews;

            stats.put("star" + star, count);

            stats.put("star" + star + "Percentage",
                    percentage);
        }

        return stats;
    }


    /* =====================================
       ADMIN REVIEWS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public List<Review> getAllReviews() {

        verifyAdminAccess();

        return reviewRepository.findAllReviewsForAdmin();
    }


    /* =====================================
       ADMIN REVIEW STATISTICS
    ===================================== */

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAdminReviewStats() {

        verifyAdminAccess();

        Map<String, Object> stats = new LinkedHashMap<>();

        long totalReviews = reviewRepository.count();

        Double averageRating =
                reviewRepository.calculateOverallAverageRating();

        stats.put("totalReviews", totalReviews);

        stats.put("averageRating",
                averageRating == null
                        ? 0.0
                        : averageRating);

        return stats;
    }
}