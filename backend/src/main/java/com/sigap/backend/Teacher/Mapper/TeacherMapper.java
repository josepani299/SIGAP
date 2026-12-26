package com.sigap.backend.Teacher.Mapper;

import org.springframework.stereotype.Component;

import com.sigap.backend.Teacher.Dto.TeacherResponse;
import com.sigap.backend.Teacher.Entity.Teacher;
import com.sigap.backend.Users.Entity.User;

@Component
public class TeacherMapper {

    public TeacherResponse toResponse(Teacher teacher) {
        User user = teacher.getUser();
        return new TeacherResponse(
                teacher.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                teacher.getPhone(),
                user.isActive());
    }
}
