package com.example.transportation.controller;

import com.example.transportation.dto.ApiResponse;
import com.example.transportation.dto.ReportDTO;
import com.example.transportation.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Reports", description = "User reports and real-time updates management")
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @Operation(summary = "Submit a report", description = "Submit a new report for a route (authenticated users only)")
    @PostMapping
    public ResponseEntity<ApiResponse<ReportDTO>> submitReport(@Valid @RequestBody ReportDTO reportDTO) {
        ReportDTO createdReport = reportService.submitReport(reportDTO);
        return ResponseEntity.ok(ApiResponse.success("Report submitted successfully", createdReport));
    }

    @Operation(summary = "Get reports", description = "Get all reports or filter by route ID")
    @GetMapping
    public ResponseEntity<ApiResponse<List<ReportDTO>>> getReports(
            @RequestParam(required = false) Long routeId) {
        List<ReportDTO> reports;
        if (routeId != null) {
            reports = reportService.getReportsByRoute(routeId);
        } else {
            reports = reportService.getAllReports();
        }
        return ResponseEntity.ok(ApiResponse.success(reports));
    }

    @Operation(summary = "Get my reports", description = "Get all reports submitted by the authenticated user")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<ReportDTO>>> getMyReports() {
        List<ReportDTO> reports = reportService.getMyReports();
        return ResponseEntity.ok(ApiResponse.success(reports));
    }

    @Operation(summary = "Update report status", description = "Approve or reject a report (Admin only)")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<ReportDTO>> updateReportStatus(
            @PathVariable Long id,
            @RequestParam String status) {
        ReportDTO updatedReport = reportService.updateReportStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Report status updated", updatedReport));
    }

    @Operation(summary = "Delete a report", description = "Delete a report (Admin or report owner)")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReport(@PathVariable Long id) {
        reportService.deleteReport(id);
        return ResponseEntity.ok(ApiResponse.success("Report deleted successfully", null));
    }
}
