package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.QuestionBank;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuestionBankRepository extends JpaRepository<QuestionBank, Long> {

    /**
     * Tìm tất cả câu hỏi theo skillTagId.
     */
    List<QuestionBank> findBySkillTagId(Long skillTagId);

    /**
     * Tìm các câu hỏi chưa bị xóa mềm theo skillTagId.
     */
    List<QuestionBank> findBySkillTagIdAndIsDeleted(Long skillTagId, Boolean isDeleted);

    /**
     * Tìm câu hỏi chưa bị xóa mềm (dùng để lấy ngân hàng câu hỏi active).
     */
    List<QuestionBank> findByIsDeleted(Boolean isDeleted);
}
