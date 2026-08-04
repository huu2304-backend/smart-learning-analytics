package com.smartlearninganalytics.service;

import com.smartlearninganalytics.dto.GoalRequestDTO;
import com.smartlearninganalytics.dto.GoalResponseDTO;
import com.smartlearninganalytics.entity.Goal;
import com.smartlearninganalytics.entity.User;
import com.smartlearninganalytics.repository.GoalRepository;
import com.smartlearninganalytics.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoalService {

    private final GoalRepository goalRepository;
    private final UserRepository userRepository;

    public GoalResponseDTO createGoal(GoalRequestDTO request) {
        // 1. Tìm user theo userId từ request
        // 2. Nếu không tìm thấy user -> báo lỗi
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.userId()));

        // 3. Tạo 1 Goal mới, gán user + targetScore + examDate
        Goal goal = Goal.builder()
                .user(user)
                .targetScore(request.targetScore())
                .examDate(request.examDate())
                .build();

        // 4. Lưu Goal vào database
        Goal savedGoal = goalRepository.save(goal);

        // 5. Chuyển Goal vừa lưu thành GoalResponseDTO, trả về
        return new GoalResponseDTO(
                savedGoal.getId(),
                savedGoal.getTargetScore(),
                savedGoal.getExamDate(),
                savedGoal.getCreatedAt()
        );
    }
}