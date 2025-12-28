package com.example.transportation.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "routes")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String origin;

    @Column(nullable = false, length = 100)
    private String destination;

    // Origin coordinates for map
    private Double originLat;
    private Double originLng;

    // Destination coordinates for map
    private Double destinationLat;
    private Double destinationLng;

    @Column(columnDefinition = "TEXT")
    private String stops;

    // JSON array of stop coordinates: [{"name":"Stop1","lat":33.8,"lng":35.5}, ...]
    @Column(columnDefinition = "TEXT")
    private String stopsCoordinates;

    @Column(columnDefinition = "TEXT")
    private String schedule;

    @Column(length = 500)
    private String description;

    @Builder.Default
    private boolean active = true;
}
