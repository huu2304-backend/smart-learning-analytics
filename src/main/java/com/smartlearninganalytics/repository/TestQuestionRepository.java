package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.TestQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestQuestionRepository extends JpaRepository<TestQuestion, Long> {

    /**
     * Tìm tất cả câu hỏi thuộc một bài Test.
     */
    List<TestQuestion> findByTestId(Long testId);

    /**
     * Tìm tất cả bài Test có chứa một câu hỏi cụ thể.
     */
    List<TestQuestion> findByQuestionId(Long questionId);

    /**
     * Kiểm tra câu hỏi đã có trong bài test chưa.
     */
    boolean existsByTestIdAndQuestionId(Long testId, Long questionId);
}
