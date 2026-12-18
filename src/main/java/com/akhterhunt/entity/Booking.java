package com.akhterhunt.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.akhterhunt.enums.BookingStatus;
import com.akhterhunt.enums.VehicleType;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // Customer Details

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;


    // Driver Details

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "driver_id")
    private User driver;


    // Pickup Location

    @Column(nullable = false)
    private String pickupLocation;


    // Drop Location

    @Column(nullable = false)
    private String dropLocation;


    // Pickup Coordinates

    private Double pickupLat;

    private Double pickupLng;


    // Drop Coordinates

    private Double dropLat;

    private Double dropLng;


    // Vehicle Type

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType vehicleType;


    // Ride Distance in KM

    @Column(nullable = false)
    private Double distance;


    // Estimated Duration in Minutes

    private Double estimatedDuration;


    // Ride Fare

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fare;


    // Booking Status

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status = BookingStatus.PENDING;


    // Booking Date and Time

    @Column(nullable = false, updatable = false)
    private LocalDateTime bookingTime;


    // Ride Start Time

    private LocalDateTime startTime;


    // Ride Completion Time

    private LocalDateTime completionTime;


    // Optimistic Locking

    @Version
    private Long version;


    // Automatically Set Booking Time

    @PrePersist
    public void onCreate() {

        if (bookingTime == null) {

            bookingTime = LocalDateTime.now();
        }

        if (status == null) {

            status = BookingStatus.PENDING;
        }
    }
}