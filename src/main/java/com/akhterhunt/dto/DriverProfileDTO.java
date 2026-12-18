package com.akhterhunt.dto;

import com.akhterhunt.enums.VehicleType;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DriverProfileDTO {

    /* =====================================
       DRIVING LICENSE NUMBER
    ===================================== */

    @NotBlank(message = "License number is required")
    @Size(
        max = 30,
        message = "License number cannot exceed 30 characters"
    )
    private String licenseNumber;


    /* =====================================
       VEHICLE REGISTRATION NUMBER
    ===================================== */

    @NotBlank(message = "Vehicle number is required")
    @Size(
        max = 20,
        message = "Vehicle number cannot exceed 20 characters"
    )
    private String vehicleNumber;


    /* =====================================
       VEHICLE MODEL
    ===================================== */

    @NotBlank(message = "Vehicle model is required")
    @Size(
        max = 100,
        message = "Vehicle model cannot exceed 100 characters"
    )
    private String vehicleModel;


    /* =====================================
       VEHICLE TYPE
    ===================================== */

    @NotNull(message = "Select vehicle type")
    private VehicleType vehicleType;

}