package com.akhterhunt.service;

import java.util.List;
import java.util.Map;

import com.akhterhunt.dto.ReviewDTO;
import com.akhterhunt.entity.Booking;
import com.akhterhunt.entity.Review;

public interface ReviewService {

    Booking getReviewableBooking(
            Long bookingId, String email);

    Review submitReview(
            ReviewDTO dto, String email);

    List<Review> getCustomerReviews(String email);

    List<Review> getDriverReviews(String email);

    Map<String, Object> getDriverRatingStats(String email);

    List<Review> getAllReviews();

    Map<String, Object> getAdminReviewStats();
}