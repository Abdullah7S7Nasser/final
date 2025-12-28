package com.example.transportation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteDTO {

    private Long id;

    @NotBlank(message = "Route name is required")
    private String name;

    @NotBlank(message = "Origin is required")
    private String origin;

    @NotBlank(message = "Destination is required")
    private String destination;

    // Map coordinates
    private Double originLat;
    private Double originLng;
    private Double destinationLat;
    private Double destinationLng;

    private String stops;
    private String stopsCoordinates;
    private String schedule;
    private String description;
}
