package com.ashkan.social.repository;

import com.ashkan.social.model.ContentReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContentReportRepository extends JpaRepository<ContentReport, Long> {
    long countByStatus(String status);
    List<ContentReport> findAllByOrderByCreatedAtDesc();
    List<ContentReport> findAllByStatusOrderByCreatedAtDesc(String status);
    boolean existsByReporterIdAndPostIdAndStatus(Long reporterId, Long postId, String status);
}
