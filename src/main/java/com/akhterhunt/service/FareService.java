package com.akhterhunt.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;
import com.akhterhunt.enums.VehicleType;

@Service
public class FareService {

    public BigDecimal calculateFare(
            VehicleType vehicleType, double distance) {

        if (vehicleType == null ||
            !Double.isFinite(distance) ||
            distance < 0.1 || distance > 1000) {

            throw new IllegalArgumentException(
                "Invalid vehicle type or distance"
            );
        }

        int baseFare;
        int ratePerKm;

        switch (vehicleType) {

            case MINI:
                baseFare = 40;
                ratePerKm = 12;
                break;

            case SEDAN:
                baseFare = 60;
                ratePerKm = 16;
                break;

            case SUV:
                baseFare = 80;
                ratePerKm = 22;
                break;

            default:
                throw new IllegalArgumentException(
                    "Invalid vehicle type"
                );
        }

        return BigDecimal.valueOf(distance)
                .multiply(BigDecimal.valueOf(ratePerKm))
                .add(BigDecimal.valueOf(baseFare))
                .setScale(2, RoundingMode.HALF_UP);
    }
}