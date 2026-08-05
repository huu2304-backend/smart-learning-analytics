package com.smartlearninganalytics.dto;

import java.time.LocalTime;

public record AvailableTimeSlotResponseDTO(
        Long id,
        Long userId,
        LocalTime startTime,
        LocalTime endTime,
        Byte dayOfWeek

) {
}
