package com.sigap.backend.Availability.Dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record AvailabilityRequest(
        @NotNull(message = "El día es obligatorio")
        DayOfWeek dayOfWeek,

        @NotNull(message = "La hora de inicio es obligatoria")
        @JsonFormat(pattern = "HH:mm")
        @Schema(type = "string", example = "14:00")
        LocalTime startTime,

        @NotNull(message = "La hora de finalización es obligatoria")
        @JsonFormat(pattern = "HH:mm")
        @Schema(type = "string", example = "18:00")
        LocalTime endTime) {
}
