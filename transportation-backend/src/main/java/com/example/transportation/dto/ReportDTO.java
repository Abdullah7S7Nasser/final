package com.example.transportation.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReportDTO {
    private Long id;
    private Long userId;
    private String username;
    private Long routeId;
    private String routeName;
    private String type;
    private String description;
    private LocalDateTime timestamp;
    private String status;
}
