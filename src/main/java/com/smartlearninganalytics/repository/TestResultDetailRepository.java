package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.TestResultDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestResultDetailRepository extends JpaRepository<TestResultDetail, Long> {

    /**
     * Tìm tất cả chi tiết theo testResultId.
     */
    List<TestResultDetail> findByTestResultId(Long testResultId);

    /**
     * Tìm các câu trả lời đúng/sai theo testResultId.
     */
    List<TestResultDetail> findByTestResultIdAndIsCorrect(Long testResultId, Boolean isCorrect);
}
