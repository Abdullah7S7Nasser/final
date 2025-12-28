package com.example.transportation.controller;

import com.example.transportation.dto.ApiResponse;
import com.example.transportation.dto.DriverDTO;
import com.example.transportation.dto.DriverRegistrationRequest;
import com.example.transportation.service.DriverService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Drivers", description = "Driver registration and management")
@RestController
@RequestMapping("/api/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @Operation(summary = "Register as a driver", description = "Submit driver registration with vehicle details (requires authentication)")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<DriverDTO>> registerAsDriver(
            @Valid @RequestBody DriverRegistrationRequest request) {
        DriverDTO driver = driverService.registerAsDriver(request);
        return ResponseEntity
                .ok(ApiResponse.success("Driver registration submitted. Awaiting admin approval.", driver));
    }

    @Operation(summary = "Get my driver profile", description = "Get current user's driver profile")
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<DriverDTO>> getMyDriverProfile() {
        DriverDTO driver = driverService.getMyDriverProfile();
        return ResponseEntity.ok(ApiResponse.success(driver));
    }

    @Operation(summary = "Get all drivers", description = "Get list of all drivers (Admin only)")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<DriverDTO>>> getAllDrivers(
            @RequestParam(required = false) String status) {
        List<DriverDTO> drivers;
        if (status != null) {
            drivers = driverService.getDriversByStatus(status);
        } else {
            drivers = driverService.getAllDrivers();
        }
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }

    @Operation(summary = "Get approved drivers", description = "Get list of approved and verified drivers (public)")
    @GetMapping("/approved")
    public ResponseEntity<ApiResponse<List<DriverDTO>>> getApprovedDrivers() {
        List<DriverDTO> drivers = driverService.getApprovedDrivers();
        return ResponseEntity.ok(ApiResponse.success(drivers));
    }

    @Operation(summary = "Get driver by ID", description = "Get specific driver details (Admin only)")
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DriverDTO>> getDriverById(@PathVariable Long id) {
        DriverDTO driver = driverService.getDriverById(id);
        return ResponseEntity.ok(ApiResponse.success(driver));
    }

    @Operation(summary = "Update driver status", description = "Approve, reject, or suspend a driver (Admin only)")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<DriverDTO>> updateDriverStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        DriverDTO driver = driverService.updateDriverStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Driver status updated to " + status, driver));
    }
}
