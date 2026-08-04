package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.TestResult;
import com.smartlearninganalytics.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestResultRepository extends JpaRepository<TestResult, Long> {

    /**
     * Tìm tất cả TestResult của một User.
     */
    List<TestResult> findByUser(User user);

    /**
     * Tìm tất cả TestResult theo userId.
     */
    List<TestResult> findByUserId(Long userId);

    /**
     * Tìm tất cả TestResult theo testId.
     */
    List<TestResult> findByTestId(Long testId);

    /**
     * Tìm TestResult mới nhất của user.
     */
    List<TestResult> findByUserIdOrderByTakenAtDesc(Long userId);
}
