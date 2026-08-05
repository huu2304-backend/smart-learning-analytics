package com.smartlearninganalytics.service;

import com.smartlearninganalytics.dto.StudySessionResponseDTO;
import com.smartlearninganalytics.entity.AvailableTimeSlot;
import com.smartlearninganalytics.entity.Goal;
import com.smartlearninganalytics.entity.SessionStatus;
import com.smartlearninganalytics.entity.SkillTag;
import com.smartlearninganalytics.entity.StudyPlan;
import com.smartlearninganalytics.entity.StudySession;
import com.smartlearninganalytics.repository.AvailableTimeSlotRepository;
import com.smartlearninganalytics.repository.GoalRepository;
import com.smartlearninganalytics.repository.SkillTagRepository;
import com.smartlearninganalytics.repository.StudyPlanRepository;
import com.smartlearninganalytics.repository.StudySessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudySessionService {

    private final StudySessionRepository studySessionRepository;
    private final StudyPlanRepository studyPlanRepository;
    private final GoalRepository goalRepository;
    private final AvailableTimeSlotRepository availableTimeSlotRepository;
    private final SkillTagRepository skillTagRepository;

    public List<StudySessionResponseDTO> generateWeeklySessions(Long goalId) {
        // 1. Tìm Goal theo goalId
        Goal goal = goalRepository.findById(goalId)
                .orElseThrow(() -> new RuntimeException("Goal not found with id: " + goalId));
        // 2. Tìm StudyPlan mới nhất của Goal đó (dùng findTopByGoalOrderByVersionDesc)
        StudyPlan studyPlan = studyPlanRepository.findTopByGoalOrderByVersionDesc(goal)
                .orElseThrow(() -> new RuntimeException("StudyPlan not found with goalId: " + goalId));
        // 3. Tìm danh sách AvailableTimeSlot của user (Goal -> user -> userId)
        List<AvailableTimeSlot> timeSlots = availableTimeSlotRepository.findByUserId(goal.getUser().getId());
        // 4. Lấy danh sách SkillTag (toàn bộ hệ thống hiện có)
        List<SkillTag> skillTags = skillTagRepository.findAll();
        if (skillTags.isEmpty()) {
            throw new RuntimeException("No SkillTags found in the system");
        }

        // 5. Lấy ngày hôm nay và giá trị dayOfWeek của nó
        LocalDate today = LocalDate.now();
        int todayValue = today.getDayOfWeek().getValue();

        // 6. Gán skill vào từng time slot (round-robin) và tạo StudySession
        List<StudySession> sessions = new ArrayList<>();
        for (int i = 0; i < timeSlots.size(); i++) {
            AvailableTimeSlot slot = timeSlots.get(i);

            // Tính số ngày cần thêm để đến đúng ngày trong tuần của slot
            int slotDayValue = slot.getDayOfWeek();
            int daysToAdd = slotDayValue - todayValue;
            if (daysToAdd <= 0) {
                daysToAdd += 7;
            }
            LocalDate sessionDate = today.plusDays(daysToAdd);

            // Round-robin qua danh sách skillTag
            SkillTag skill = skillTags.get(i % skillTags.size());

            sessions.add(StudySession.builder()
                    .studyPlan(studyPlan)
                    .skillTag(skill)
                    .sessionDate(sessionDate)
                    .startTime(slot.getStartTime())
                    .endTime(slot.getEndTime())
                    .status(SessionStatus.PENDING)
                    .build());
        }

        // 7. Lưu tất cả session và map sang DTO
        return studySessionRepository.saveAll(sessions).stream()
                .map(s -> new StudySessionResponseDTO(
                        s.getId(),
                        s.getStudyPlan().getId(),
                        s.getSkillTag().getId(),
                        s.getSkillTag().getName(),
                        s.getSessionDate(),
                        s.getStartTime(),
                        s.getEndTime(),
                        s.getStatus().name()
                ))
                .toList();
    }

    public StudySessionResponseDTO getById(Long id) {
        StudySession studySession = studySessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("StudySession not found with id: " + id));
        return new StudySessionResponseDTO(
                studySession.getId(),
                studySession.getStudyPlan().getId(),
                studySession.getSkillTag().getId(),
                studySession.getSkillTag().getName(),
                studySession.getSessionDate(),
                studySession.getStartTime(),
                studySession.getEndTime(),
                studySession.getStatus().name()
        );
    }

    public List<StudySessionResponseDTO> getByStudyPlanId(Long studyPlanId) {
        List<StudySession> sessions = studySessionRepository.findByStudyPlanId(studyPlanId);
        return sessions.stream()
                .map(s -> new StudySessionResponseDTO(
                        s.getId(),
                        s.getStudyPlan().getId(),
                        s.getSkillTag().getId(),
                        s.getSkillTag().getName(),
                        s.getSessionDate(),
                        s.getStartTime(),
                        s.getEndTime(),
                        s.getStatus().name()
                ))
                .toList();
    }

    public StudySessionResponseDTO updateStatus(Long id, SessionStatus newStatus) {
        StudySession studySession = studySessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("StudySession not found with id: " + id));
        studySession.setStatus(newStatus);
        studySessionRepository.save(studySession);
        return new StudySessionResponseDTO(
                studySession.getId(),
                studySession.getStudyPlan().getId(),
                studySession.getSkillTag().getId(),
                studySession.getSkillTag().getName(),
                studySession.getSessionDate(),
                studySession.getStartTime(),
                studySession.getEndTime(),
                studySession.getStatus().name()
        );
    }

    public void delete(Long id) {
        StudySession  studySession = studySessionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("StudySession not found with id: " + id));
        studySessionRepository.delete(studySession);
    }

}
