package com.example.transportation.service;

import com.example.transportation.dto.DriverDTO;
import com.example.transportation.dto.DriverRegistrationRequest;
import com.example.transportation.exception.DuplicateResourceException;
import com.example.transportation.exception.ResourceNotFoundException;
import com.example.transportation.model.Driver;
import com.example.transportation.model.User;
import com.example.transportation.model.Vehicle;
import com.example.transportation.repository.DriverRepository;
import com.example.transportation.repository.UserRepository;
import com.example.transportation.repository.VehicleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    @Transactional
    public DriverDTO registerAsDriver(DriverRegistrationRequest request) {
        String username = getCurrentUsername();
        log.info("User {} registering as driver", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));

        if (driverRepository.existsByUserId(user.getId())) {
            throw new DuplicateResourceException("Driver registration already exists for this user");
        }

        if (driverRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new DuplicateResourceException("Driver", "license number", request.getLicenseNumber());
        }

        if (vehicleRepository.existsByPlateNumber(request.getPlateNumber())) {
            throw new DuplicateResourceException("Vehicle", "plate number", request.getPlateNumber());
        }

        // Create vehicle
        Vehicle vehicle = Vehicle.builder()
                .type(Vehicle.VehicleType.valueOf(request.getVehicleType().toUpperCase()))
                .plateNumber(request.getPlateNumber().toUpperCase())
                .make(request.getVehicleMake())
                .model(request.getVehicleModel())
                .color(request.getVehicleColor())
                .capacity(request.getVehicleCapacity())
                .year(request.getVehicleYear())
                .build();

        // Create driver
        Driver driver = Driver.builder()
                .user(user)
                .vehicle(vehicle)
                .licenseNumber(request.getLicenseNumber().toUpperCase())
                .phoneNumber(request.getPhoneNumber())
                .status(Driver.DriverStatus.PENDING)
                .verified(false)
                .build();

        Driver savedDriver = driverRepository.save(driver);
        log.info("Driver registration submitted for user {}, awaiting approval", username);

        return mapToDTO(savedDriver);
    }

    public DriverDTO getMyDriverProfile() {
        String username = getCurrentUsername();
        Driver driver = driverRepository.findByUserUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Driver profile not found"));
        return mapToDTO(driver);
    }

    public List<DriverDTO> getAllDrivers() {
        log.debug("Fetching all drivers");
        return driverRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DriverDTO> getDriversByStatus(String status) {
        log.debug("Fetching drivers with status: {}", status);
        Driver.DriverStatus driverStatus = Driver.DriverStatus.valueOf(status.toUpperCase());
        return driverRepository.findByStatus(driverStatus).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<DriverDTO> getApprovedDrivers() {
        log.debug("Fetching approved and verified drivers");
        return driverRepository.findByStatusAndVerified(Driver.DriverStatus.APPROVED, true).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public DriverDTO updateDriverStatus(Long driverId, String status) {
        log.info("Updating driver {} status to {}", driverId, status);

        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", driverId));

        Driver.DriverStatus newStatus = Driver.DriverStatus.valueOf(status.toUpperCase());
        driver.setStatus(newStatus);

        if (newStatus == Driver.DriverStatus.APPROVED) {
            driver.setVerified(true);
            driver.setApprovedAt(LocalDateTime.now());
            // Update user role to DRIVER (you might want to add DRIVER role)
        }

        Driver updatedDriver = driverRepository.save(driver);
        log.info("Driver {} status updated to {}", driverId, status);

        return mapToDTO(updatedDriver);
    }

    public DriverDTO getDriverById(Long id) {
        Driver driver = driverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Driver", id));
        return mapToDTO(driver);
    }

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private DriverDTO mapToDTO(Driver driver) {
        DriverDTO dto = DriverDTO.builder()
                .id(driver.getId())
                .userId(driver.getUser().getId())
                .username(driver.getUser().getUsername())
                .email(driver.getUser().getEmail())
                .licenseNumber(driver.getLicenseNumber())
                .phoneNumber(driver.getPhoneNumber())
                .status(driver.getStatus().name())
                .verified(driver.isVerified())
                .registeredAt(driver.getRegisteredAt())
                .approvedAt(driver.getApprovedAt())
                .build();

        if (driver.getVehicle() != null) {
            Vehicle v = driver.getVehicle();
            dto.setVehicleId(v.getId());
            dto.setVehicleType(v.getType().name());
            dto.setPlateNumber(v.getPlateNumber());
            dto.setVehicleMake(v.getMake());
            dto.setVehicleModel(v.getModel());
            dto.setVehicleColor(v.getColor());
            dto.setVehicleCapacity(v.getCapacity());
            dto.setVehicleYear(v.getYear());
        }

        return dto;
    }
}
