package com.smartlearninganalytics.repository;

import com.smartlearninganalytics.entity.Goal;
import com.smartlearninganalytics.entity.StudyPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, Long> {

    /**
     * Tìm tất cả StudyPlan thuộc về một Goal.
     */
    List<StudyPlan> findByGoal(Goal goal);

    /**
     * Tìm tất cả StudyPlan theo goalId.
     */
    List<StudyPlan> findByGoalId(Long goalId);

    /**
     * Tìm StudyPlan mới nhất (version cao nhất) của một Goal.
     */
    Optional<StudyPlan> findTopByGoalOrderByVersionDesc(Goal goal);
}
