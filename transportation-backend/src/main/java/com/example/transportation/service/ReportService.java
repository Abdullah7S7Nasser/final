package com.example.transportation.service;

import com.example.transportation.dto.ReportDTO;
import com.example.transportation.exception.ResourceNotFoundException;
import com.example.transportation.exception.UnauthorizedException;
import com.example.transportation.model.Report;
import com.example.transportation.model.Route;
import com.example.transportation.model.User;
import com.example.transportation.repository.ReportRepository;
import com.example.transportation.repository.RouteRepository;
import com.example.transportation.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;
    private final RouteRepository routeRepository;
    private final UserRepository userRepository;

    public ReportDTO submitReport(ReportDTO reportDTO) {
        String username = getCurrentUsername();
        log.info("User {} submitting report for route {}", username, reportDTO.getRouteId());

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        Route route = routeRepository.findById(reportDTO.getRouteId())
                .orElseThrow(() -> new ResourceNotFoundException("Route", reportDTO.getRouteId()));

        Report report = new Report();
        report.setUser(user);
        report.setRoute(route);
        report.setType(Report.ReportType.valueOf(reportDTO.getType().toUpperCase()));
        report.setDescription(reportDTO.getDescription());
        report.setTimestamp(LocalDateTime.now());
        report.setStatus(Report.ReportStatus.PENDING);

        Report savedReport = reportRepository.save(report);
        log.info("Report submitted successfully with id: {}", savedReport.getId());
        return mapToDTO(savedReport);
    }

    public List<ReportDTO> getReportsByRoute(Long routeId) {
        log.debug("Fetching reports for route: {}", routeId);
        if (!routeRepository.existsById(routeId)) {
            throw new ResourceNotFoundException("Route", routeId);
        }
        return reportRepository.findByRouteIdOrderByTimestampDesc(routeId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ReportDTO> getAllReports() {
        log.debug("Fetching all reports");
        return reportRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ReportDTO> getMyReports() {
        String username = getCurrentUsername();
        log.debug("Fetching reports for user: {}", username);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", username));
        return reportRepository.findByUserIdOrderByTimestampDesc(user.getId())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public ReportDTO updateReportStatus(Long id, String status) {
        log.info("Updating report {} status to {}", id, status);
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report", id));
        report.setStatus(Report.ReportStatus.valueOf(status.toUpperCase()));
        Report updatedReport = reportRepository.save(report);
        log.info("Report status updated successfully");
        return mapToDTO(updatedReport);
    }

    public void deleteReport(Long id) {
        log.info("Deleting report: {}", id);
        Report report = reportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Report", id));

        String username = getCurrentUsername();
        boolean isAdmin = SecurityContextHolder.getContext().getAuthentication()
                .getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !report.getUser().getUsername().equals(username)) {
            throw new UnauthorizedException("You can only delete your own reports");
        }

        reportRepository.deleteById(id);
        log.info("Report deleted successfully: {}", id);
    }

    private String getCurrentUsername() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private ReportDTO mapToDTO(Report report) {
        ReportDTO dto = new ReportDTO();
        dto.setId(report.getId());
        dto.setUserId(report.getUser().getId());
        dto.setUsername(report.getUser().getUsername());
        dto.setRouteId(report.getRoute().getId());
        dto.setRouteName(report.getRoute().getName());
        dto.setType(report.getType().name());
        dto.setDescription(report.getDescription());
        dto.setTimestamp(report.getTimestamp());
        dto.setStatus(report.getStatus().name());
        return dto;
    }
}
