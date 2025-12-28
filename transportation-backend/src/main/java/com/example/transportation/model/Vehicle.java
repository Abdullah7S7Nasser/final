package com.example.transportation.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vehicles")
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleType type;

    @Column(nullable = false, unique = true, length = 20)
    private String plateNumber;

    @Column(length = 50)
    private String make;

    @Column(length = 50)
    private String model;

    @Column(length = 20)
    private String color;

    private Integer capacity;

    private Integer year;

    @Builder.Default
    private LocalDateTime registeredAt = LocalDateTime.now();

    public enum VehicleType {
        BUS, VAN, CAR, MOTORCYCLE, MINIBUS
    }
}
