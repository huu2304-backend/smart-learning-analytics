package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.DiagnosticReport;
import com.smartlearninganalytics.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiagnosticReportRepository extends JpaRepository<DiagnosticReport, Long> {

    /**
     * Tìm tất cả DiagnosticReport của một User.
     */
    List<DiagnosticReport> findByUser(User user);

    /**
     * Tìm tất cả DiagnosticReport theo userId.
     */
    List<DiagnosticReport> findByUserId(Long userId);

    /**
     * Tìm tất cả DiagnosticReport theo testResultId.
     */
    List<DiagnosticReport> findByTestResultId(Long testResultId);
}
