package com.example.transportation.service;

import com.example.transportation.dto.RouteDTO;
import com.example.transportation.exception.ResourceNotFoundException;
import com.example.transportation.model.Route;
import com.example.transportation.repository.RouteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class RouteService {

    private final RouteRepository routeRepository;

    public List<RouteDTO> getAllRoutes() {
        log.debug("Fetching all routes");
        return routeRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public RouteDTO getRouteById(Long id) {
        log.debug("Fetching route with id: {}", id);
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route", id));
        return mapToDTO(route);
    }

    public List<RouteDTO> searchRoutes(String origin, String destination) {
        log.debug("Searching routes from {} to {}", origin, destination);
        return routeRepository.findByOriginContainingIgnoreCaseAndDestinationContainingIgnoreCase(origin, destination)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public RouteDTO createRoute(RouteDTO routeDTO) {
        log.info("Creating new route: {}", routeDTO.getName());
        Route route = mapToEntity(routeDTO);
        Route savedRoute = routeRepository.save(route);
        log.info("Route created with id: {}", savedRoute.getId());
        return mapToDTO(savedRoute);
    }

    public RouteDTO updateRoute(Long id, RouteDTO routeDTO) {
        log.info("Updating route with id: {}", id);
        Route route = routeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Route", id));

        route.setName(routeDTO.getName());
        route.setOrigin(routeDTO.getOrigin());
        route.setDestination(routeDTO.getDestination());
        route.setOriginLat(routeDTO.getOriginLat());
        route.setOriginLng(routeDTO.getOriginLng());
        route.setDestinationLat(routeDTO.getDestinationLat());
        route.setDestinationLng(routeDTO.getDestinationLng());
        route.setStops(routeDTO.getStops());
        route.setStopsCoordinates(routeDTO.getStopsCoordinates());
        route.setSchedule(routeDTO.getSchedule());
        route.setDescription(routeDTO.getDescription());

        Route updatedRoute = routeRepository.save(route);
        log.info("Route updated successfully: {}", id);
        return mapToDTO(updatedRoute);
    }

    public void deleteRoute(Long id) {
        log.info("Deleting route with id: {}", id);
        if (!routeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Route", id);
        }
        routeRepository.deleteById(id);
        log.info("Route deleted successfully: {}", id);
    }

    private RouteDTO mapToDTO(Route route) {
        return RouteDTO.builder()
                .id(route.getId())
                .name(route.getName())
                .origin(route.getOrigin())
                .destination(route.getDestination())
                .originLat(route.getOriginLat())
                .originLng(route.getOriginLng())
                .destinationLat(route.getDestinationLat())
                .destinationLng(route.getDestinationLng())
                .stops(route.getStops())
                .stopsCoordinates(route.getStopsCoordinates())
                .schedule(route.getSchedule())
                .description(route.getDescription())
                .build();
    }

    private Route mapToEntity(RouteDTO dto) {
        return Route.builder()
                .name(dto.getName())
                .origin(dto.getOrigin())
                .destination(dto.getDestination())
                .originLat(dto.getOriginLat())
                .originLng(dto.getOriginLng())
                .destinationLat(dto.getDestinationLat())
                .destinationLng(dto.getDestinationLng())
                .stops(dto.getStops())
                .stopsCoordinates(dto.getStopsCoordinates())
                .schedule(dto.getSchedule())
                .description(dto.getDescription())
                .active(true)
                .build();
    }
}
