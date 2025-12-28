package com.example.transportation.controller;

import com.example.transportation.dto.ApiResponse;
import com.example.transportation.dto.RouteDTO;
import com.example.transportation.service.RouteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Routes", description = "Public transportation routes management")
@RestController
@RequestMapping("/api/routes")
@RequiredArgsConstructor
public class RouteController {

    private final RouteService routeService;

    @Operation(summary = "Get all routes", description = "Retrieve all available routes or search by origin and destination")
    @GetMapping
    public ResponseEntity<ApiResponse<List<RouteDTO>>> getAllRoutes(
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        List<RouteDTO> routes;
        if (origin != null && destination != null) {
            routes = routeService.searchRoutes(origin, destination);
        } else {
            routes = routeService.getAllRoutes();
        }
        return ResponseEntity.ok(ApiResponse.success(routes));
    }

    @Operation(summary = "Get route by ID", description = "Retrieve a specific route by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RouteDTO>> getRouteById(@PathVariable Long id) {
        RouteDTO route = routeService.getRouteById(id);
        return ResponseEntity.ok(ApiResponse.success(route));
    }

    @Operation(summary = "Create a new route", description = "Create a new route (Admin only)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RouteDTO>> createRoute(@Valid @RequestBody RouteDTO routeDTO) {
        RouteDTO createdRoute = routeService.createRoute(routeDTO);
        return ResponseEntity.ok(ApiResponse.success("Route created successfully", createdRoute));
    }

    @Operation(summary = "Update a route", description = "Update an existing route (Admin only)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RouteDTO>> updateRoute(@PathVariable Long id,
            @Valid @RequestBody RouteDTO routeDTO) {
        RouteDTO updatedRoute = routeService.updateRoute(id, routeDTO);
        return ResponseEntity.ok(ApiResponse.success("Route updated successfully", updatedRoute));
    }

    @Operation(summary = "Delete a route", description = "Delete a route (Admin only)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteRoute(@PathVariable Long id) {
        routeService.deleteRoute(id);
        return ResponseEntity.ok(ApiResponse.success("Route deleted successfully", null));
    }
}
