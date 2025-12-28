package com.example.transportation.repository;

import com.example.transportation.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByUserId(Long userId);

    Optional<Driver> findByUserUsername(String username);

    boolean existsByUserId(Long userId);

    boolean existsByLicenseNumber(String licenseNumber);

    List<Driver> findByStatus(Driver.DriverStatus status);

    List<Driver> findByStatusAndVerified(Driver.DriverStatus status, boolean verified);
}
