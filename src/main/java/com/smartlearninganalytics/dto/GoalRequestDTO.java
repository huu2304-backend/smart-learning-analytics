package com.smartlearninganalytics.dto;

import java.time.LocalDate;

public record GoalRequestDTO(
        Long userId,
        Integer targetScore,
        LocalDate examDate) {
}