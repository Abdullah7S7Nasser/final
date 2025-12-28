package com.example.transportation.repository;

import com.example.transportation.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByRouteIdOrderByTimestampDesc(Long routeId);

    List<Report> findByStatusOrderByTimestampDesc(Report.ReportStatus status);

    List<Report> findByUserIdOrderByTimestampDesc(Long userId);
}
