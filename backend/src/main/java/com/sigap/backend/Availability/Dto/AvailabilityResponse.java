package com.sigap.backend.Availability.Dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;

public record AvailabilityResponse(
        Long id,
        DayOfWeek dayOfWeek,
        @JsonFormat(pattern = "HH:mm") @Schema(type = "string", example = "14:00") LocalTime startTime,
        @JsonFormat(pattern = "HH:mm") @Schema(type = "string", example = "18:00") LocalTime endTime) {
}
