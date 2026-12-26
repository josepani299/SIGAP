package com.sigap.backend.Teacher.Dto;

public record TeacherResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        boolean active) {
}
