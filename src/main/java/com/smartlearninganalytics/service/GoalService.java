package com.smartlearninganalytics.service;

import com.smartlearninganalytics.dto.GoalRequestDTO;
import com.smartlearninganalytics.dto.GoalResponseDTO;
import com.smartlearninganalytics.entity.Goal;
import com.smartlearninganalytics.entity.StudyPlan;
import com.smartlearninganalytics.entity.User;
import com.smartlearninganalytics.repository.GoalRepository;
import com.smartlearninganalytics.repository.StudyPlanRepository;
import com.smartlearninganalytics.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final StudyPlanRepository studyPlanRepository;

    public GoalResponseDTO createGoal(GoalRequestDTO request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.userId()));
        Goal goal = Goal.builder()
                .user(user)
                .targetScore(request.targetScore())
                .examDate(request.examDate())
                .build();
        Goal savedGoal = goalRepository.save(goal);
        StudyPlan studyPlan = StudyPlan.builder()
                .goal(savedGoal)
                .version(1)
                .build();
        studyPlanRepository.save(studyPlan);
        return new GoalResponseDTO(
                savedGoal.getId(),
                savedGoal.getTargetScore(),
                savedGoal.getExamDate(),
                savedGoal.getCreatedAt()
        );

    }
    public GoalResponseDTO getGoalById(Long goalId) {
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Goal not found with id: " + goalId));

        return new GoalResponseDTO(
                goal.getId(),
                goal.getTargetScore(),
                goal.getExamDate(),
                goal.getCreatedAt()
        );
    }
    public List<GoalResponseDTO> getGoalsByUserId(Long userId) {
        List<Goal> goals = goalRepository.findByUserId(userId);

        return goals.stream()
                .map(goal -> new GoalResponseDTO(
                        goal.getId(),
                        goal.getTargetScore(),
                        goal.getExamDate(),
                        goal.getCreatedAt()
                ))
                .toList();
    }
    public GoalResponseDTO updateGoal(Long id, GoalRequestDTO request) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found with id: " + id));
        goal.setExamDate(request.examDate());
        goal.setTargetScore(request.targetScore());
        goalRepository.save(goal);

        return new GoalResponseDTO(
                goal.getId(),
                goal.getTargetScore(),
                goal.getExamDate(),
                goal.getCreatedAt()
        );
    }

    public void deleteGoal(Long id) {
        Goal goal = goalRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Goal not found with id: " + id));
        goalRepository.delete(goal);

    }
}