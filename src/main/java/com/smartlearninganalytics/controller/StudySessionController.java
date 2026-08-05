package com.smartlearninganalytics.controller;

import com.smartlearninganalytics.dto.StudySessionResponseDTO;
import com.smartlearninganalytics.entity.SessionStatus;
import com.smartlearninganalytics.service.StudySessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/study-sessions")
@RequiredArgsConstructor
public class StudySessionController {

    private final StudySessionService studySessionService;

    @PostMapping("/generate")
    public ResponseEntity<List<StudySessionResponseDTO>> generateWeeklySessions(
            @RequestParam Long goalId) {
        List<StudySessionResponseDTO> sessions = studySessionService.generateWeeklySessions(goalId);
        return ResponseEntity.status(HttpStatus.CREATED).body(sessions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudySessionResponseDTO> getStudySessionById(@PathVariable Long id) {
        StudySessionResponseDTO session = studySessionService.getById(id);
        return ResponseEntity.ok(session);
    }

    @GetMapping
    public ResponseEntity<List<StudySessionResponseDTO>> getStudySessionsByStudyPlanId(
            @RequestParam Long studyPlanId) {
        List<StudySessionResponseDTO> sessions = studySessionService.getByStudyPlanId(studyPlanId);
        return ResponseEntity.ok(sessions);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<StudySessionResponseDTO> updateStatus(
            @PathVariable Long id,
            @RequestParam SessionStatus status) {
        StudySessionResponseDTO updated = studySessionService.updateStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudySession(@PathVariable Long id) {
        studySessionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}