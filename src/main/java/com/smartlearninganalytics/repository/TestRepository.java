package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.Test;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long> {

    /**
     * Tìm Test theo tiêu đề (không phân biệt hoa thường).
     */
    Optional<Test> findByTitleIgnoreCase(String title);
}
