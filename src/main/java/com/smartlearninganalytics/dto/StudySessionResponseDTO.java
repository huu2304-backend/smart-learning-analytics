package com.smartlearninganalytics.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record StudySessionResponseDTO(
        Long id,
        Long studyPlanId,
        Long skillTagId,
        String skillTagName,
        LocalDate sessionDate,
        LocalTime startTime,
        LocalTime endTime,
        String status) {
}
