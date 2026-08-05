package com.smartlearninganalytics.dto;

import java.time.LocalDateTime;
import java.time.LocalTime;

public record AvailableTimeSlotRequestDTO(
        Long userId,
        LocalTime startTime,
        LocalTime endTime,
        Byte dayOfWeek

) {
}
