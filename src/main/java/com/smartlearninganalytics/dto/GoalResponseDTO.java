package com.smartlearninganalytics.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record GoalResponseDTO(
        Long id,
        Integer targetScore,
        LocalDate examDate,
        LocalDateTime createdAt) {
}