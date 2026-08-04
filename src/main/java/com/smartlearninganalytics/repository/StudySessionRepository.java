package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.SessionStatus;
import com.smartlearninganalytics.entity.StudyPlan;
import com.smartlearninganalytics.entity.StudySession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    /**
     * Tìm tất cả StudySession thuộc về một StudyPlan.
     */
    List<StudySession> findByStudyPlan(StudyPlan studyPlan);

    /**
     * Tìm tất cả StudySession theo studyPlanId.
     */
    List<StudySession> findByStudyPlanId(Long studyPlanId);

    /**
     * Tìm StudySession theo studyPlanId và trạng thái.
     */
    List<StudySession> findByStudyPlanIdAndStatus(Long studyPlanId, SessionStatus status);

    /**
     * Tìm StudySession theo studyPlanId trong khoảng ngày.
     */
    List<StudySession> findByStudyPlanIdAndSessionDateBetween(
            Long studyPlanId, LocalDate from, LocalDate to);
}
