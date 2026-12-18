package com.akhterhunt.dto;

import com.akhterhunt.enums.VehicleType;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingDTO {

    /* =====================================
       PICKUP LOCATION
    ===================================== */

    @NotBlank(message = "Pickup location is required")
    @Size(
        max = 255,
        message = "Pickup location cannot exceed 255 characters"
    )
    private String pickupLocation;


    /* =====================================
       DROP LOCATION
    ===================================== */

    @NotBlank(message = "Drop location is required")
    @Size(
        max = 255,
        message = "Drop location cannot exceed 255 characters"
    )
    private String dropLocation;


    /* =====================================
       VEHICLE TYPE
    ===================================== */

    @NotNull(message = "Select vehicle type")
    private VehicleType vehicleType;


    /* =====================================
       DISTANCE
    ===================================== */

    // Used for frontend compatibility.
    // Actual distance is calculated on the server.

    private Double distance;


    /* =====================================
       PICKUP COORDINATES
    ===================================== */

    @NotNull(message = "Select pickup location from the map")
    @DecimalMin(
        value = "-90.0",
        message = "Invalid pickup latitude"
    )
    @DecimalMax(
        value = "90.0",
        message = "Invalid pickup latitude"
    )
    private Double pickupLat;


    @NotNull(message = "Pickup longitude is required")
    @DecimalMin(
        value = "-180.0",
        message = "Invalid pickup longitude"
    )
    @DecimalMax(
        value = "180.0",
        message = "Invalid pickup longitude"
    )
    private Double pickupLng;


    /* =====================================
       DROP COORDINATES
    ===================================== */

    @NotNull(message = "Select drop location from the map")
    @DecimalMin(
        value = "-90.0",
        message = "Invalid drop latitude"
    )
    @DecimalMax(
        value = "90.0",
        message = "Invalid drop latitude"
    )
    private Double dropLat;


    @NotNull(message = "Drop longitude is required")
    @DecimalMin(
        value = "-180.0",
        message = "Invalid drop longitude"
    )
    @DecimalMax(
        value = "180.0",
        message = "Invalid drop longitude"
    )
    private Double dropLng;


    /* =====================================
       VALIDATE PICKUP AND DROP LOCATION
    ===================================== */

    @AssertTrue(
        message = "Pickup and drop locations must be different"
    )
    public boolean isDifferentLocations() {

        if (pickupLocation == null ||
                dropLocation == null ||
                pickupLocation.isBlank() ||
                dropLocation.isBlank()) {

            return true;
        }

        return !pickupLocation.trim()
                .equalsIgnoreCase(dropLocation.trim());
    }


    /* =====================================
       VALIDATE FINITE COORDINATES
    ===================================== */

    @AssertTrue(
        message = "Invalid map coordinates. Select locations again"
    )
    public boolean isValidCoordinates() {

        return isFiniteCoordinate(pickupLat) &&
               isFiniteCoordinate(pickupLng) &&
               isFiniteCoordinate(dropLat) &&
               isFiniteCoordinate(dropLng);
    }


    private boolean isFiniteCoordinate(Double coordinate) {

        return coordinate == null ||
               Double.isFinite(coordinate);
    }


    /* =====================================
       VALIDATE DIFFERENT COORDINATES
    ===================================== */

    @AssertTrue(
        message = "Pickup and drop points cannot be the same"
    )
    public boolean isDifferentCoordinates() {

        if (pickupLat == null ||
                pickupLng == null ||
                dropLat == null ||
                dropLng == null) {

            return true;
        }

        return !(pickupLat.doubleValue() ==
                    dropLat.doubleValue() &&
                 pickupLng.doubleValue() ==
                    dropLng.doubleValue());
    }
}