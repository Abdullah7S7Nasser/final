package com.example.transportation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DriverDTO {

    private Long id;
    private Long userId;
    private String username;
    private String email;
    private String licenseNumber;
    private String phoneNumber;
    private String status;
    private boolean verified;
    private LocalDateTime registeredAt;
    private LocalDateTime approvedAt;

    // Vehicle info
    private Long vehicleId;
    private String vehicleType;
    private String plateNumber;
    private String vehicleMake;
    private String vehicleModel;
    private String vehicleColor;
    private Integer vehicleCapacity;
    private Integer vehicleYear;
}
