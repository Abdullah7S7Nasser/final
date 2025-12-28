package com.example.transportation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverRegistrationRequest {

    @NotBlank(message = "License number is required")
    @Pattern(regexp = "^[A-Z0-9-]{5,20}$", message = "License number must be 5-20 characters (letters, numbers, dashes)")
    private String licenseNumber;

    @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Phone number must be valid")
    private String phoneNumber;

    // Vehicle details
    @NotNull(message = "Vehicle type is required")
    private String vehicleType;

    @NotBlank(message = "Plate number is required")
    @Pattern(regexp = "^[A-Z0-9 -]{3,15}$", message = "Plate number must be 3-15 characters")
    private String plateNumber;

    private String vehicleMake;
    private String vehicleModel;
    private String vehicleColor;
    private Integer vehicleCapacity;
    private Integer vehicleYear;
}
