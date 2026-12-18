package com.akhterhunt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.akhterhunt.entity.DriverProfile;

@Repository
public interface DriverProfileRepository
        extends JpaRepository<DriverProfile, Long> {

    Optional<DriverProfile> findByUserId(Long userId);

    boolean existsByLicenseNumberAndUserIdNot(
            String licenseNumber, Long userId);

    boolean existsByVehicleNumberAndUserIdNot(
            String vehicleNumber, Long userId);

    @Query(value = """
        SELECT * FROM driver_profiles
        WHERE user_id = :userId
        FOR UPDATE
        """, nativeQuery = true)
    Optional<DriverProfile> findByUserIdForUpdate(
            @Param("userId") Long userId);
}