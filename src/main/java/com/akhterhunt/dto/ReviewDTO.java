package com.akhterhunt.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewDTO {

    /* =====================================
       BOOKING ID
    ===================================== */

    @NotNull(message = "Booking ID is required")
    @Positive(message = "Invalid booking ID")
    private Long bookingId;


    /* =====================================
       DRIVER RATING
    ===================================== */

    @NotNull(message = "Please select a rating")

    @Min(
        value = 1,
        message = "Minimum rating is 1"
    )

    @Max(
        value = 5,
        message = "Maximum rating is 5"
    )
    private Integer rating;


    /* =====================================
       CUSTOMER FEEDBACK
    ===================================== */

    @Size(
        max = 1000,
        message = "Feedback cannot exceed 1000 characters"
    )
    private String comment;

}