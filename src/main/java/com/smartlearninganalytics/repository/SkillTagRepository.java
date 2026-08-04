package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.SkillTag;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SkillTagRepository extends JpaRepository<SkillTag, Long> {

    /**
     * Tìm SkillTag theo tên (không phân biệt hoa thường).
     */
    Optional<SkillTag> findByNameIgnoreCase(String name);
}
