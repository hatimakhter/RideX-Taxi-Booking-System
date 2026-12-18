package com.akhterhunt.service;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import com.akhterhunt.enums.VehicleType;

public class FareServiceTest {

    private FareService fareService;

    @BeforeEach
    void setUp() {
        fareService = new FareService();
    }

    // Test 1: MINI fare
    @Test
    void testMiniFare() {

        BigDecimal fare = fareService.calculateFare(
                VehicleType.MINI, 10);

        assertEquals(new BigDecimal("160.00"), fare);
    }

    // Test 2: SEDAN fare
    @Test
    void testSedanFare() {

        BigDecimal fare = fareService.calculateFare(
                VehicleType.SEDAN, 10);

        assertEquals(new BigDecimal("220.00"), fare);
    }

    // Test 3: SUV fare
    @Test
    void testSuvFare() {

        BigDecimal fare = fareService.calculateFare(
                VehicleType.SUV, 10);

        assertEquals(new BigDecimal("300.00"), fare);
    }

    // Test 4: Decimal distance
    @Test
    void testDecimalDistance() {

        BigDecimal fare = fareService.calculateFare(
                VehicleType.MINI, 5.5);

        assertEquals(new BigDecimal("106.00"), fare);
    }

    // Test 5: Fare rounding
    @Test
    void testFareRounding() {

        BigDecimal fare = fareService.calculateFare(
                VehicleType.MINI, 1.234);

        assertEquals(new BigDecimal("54.81"), fare);
    }

    // Test 6: Minimum valid distance
    @Test
    void testMinimumDistance() {

        BigDecimal fare = fareService.calculateFare(
                VehicleType.MINI, 0.1);

        assertEquals(new BigDecimal("41.20"), fare);
    }

    // Test 7: Maximum valid distance
    @Test
    void testMaximumDistance() {

        BigDecimal fare = fareService.calculateFare(
                VehicleType.SUV, 1000);

        assertEquals(new BigDecimal("22080.00"), fare);
    }

    // Test 8: Zero distance
    @Test
    void testZeroDistance() {

        assertThrows(IllegalArgumentException.class, () ->
            fareService.calculateFare(VehicleType.MINI, 0)
        );
    }

    // Test 9: Negative distance
    @Test
    void testNegativeDistance() {

        assertThrows(IllegalArgumentException.class, () ->
            fareService.calculateFare(VehicleType.MINI, -5)
        );
    }

    // Test 10: Below minimum distance
    @Test
    void testBelowMinimumDistance() {

        assertThrows(IllegalArgumentException.class, () ->
            fareService.calculateFare(VehicleType.MINI, 0.05)
        );
    }

    // Test 11: Above maximum distance
    @Test
    void testAboveMaximumDistance() {

        assertThrows(IllegalArgumentException.class, () ->
            fareService.calculateFare(VehicleType.SUV, 1001)
        );
    }

    // Test 12: Null vehicle type
    @Test
    void testNullVehicleType() {

        assertThrows(IllegalArgumentException.class, () ->
            fareService.calculateFare(null, 10)
        );
    }

    // Test 13: NaN distance
    @Test
    void testNaNDistance() {

        assertThrows(IllegalArgumentException.class, () ->
            fareService.calculateFare(
                VehicleType.MINI, Double.NaN)
        );
    }

    // Test 14: Infinite distance
    @Test
    void testInfiniteDistance() {

        assertThrows(IllegalArgumentException.class, () ->
            fareService.calculateFare(
                VehicleType.MINI, Double.POSITIVE_INFINITY)
        );
    }
}