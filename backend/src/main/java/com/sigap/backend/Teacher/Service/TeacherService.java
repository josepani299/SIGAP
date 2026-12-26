package com.sigap.backend.Teacher.Service;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sigap.backend.Exceptions.BadRequestException;
import com.sigap.backend.Exceptions.ConflictException;
import com.sigap.backend.Exceptions.ResourceNotFoundException;
import com.sigap.backend.Teacher.Dto.CreateTeacherRequest;
import com.sigap.backend.Teacher.Dto.TeacherResponse;
import com.sigap.backend.Teacher.Dto.UpdateTeacherRequest;
import com.sigap.backend.Teacher.Entity.Teacher;
import com.sigap.backend.Teacher.Mapper.TeacherMapper;
import com.sigap.backend.Teacher.Repository.TeacherRepository;
import com.sigap.backend.Users.Entity.Role;
import com.sigap.backend.Users.Entity.User;
import com.sigap.backend.Users.Repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherService {

    // BCrypt no admite contraseñas de más de 72 bytes
    private static final int BCRYPT_MAX_BYTES = 72;

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TeacherMapper teacherMapper;

    @Transactional
    public TeacherResponse create(CreateTeacherRequest request) {
        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new BadRequestException("La contraseña es demasiado larga");
        }
        String email = normalizeEmail(request.email());
        validateEmailAvailable(email);

        User user = new User();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.PROFESOR);

        Teacher teacher = new Teacher();
        teacher.setUser(userRepository.save(user));
        teacher.setPhone(normalizePhone(request.phone()));
        Teacher saved = teacherRepository.save(teacher);

        log.info("Profesor registrado con id {}", saved.getId());
        return teacherMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> findAll(boolean includeInactive) {
        List<Teacher> teachers = includeInactive
                ? teacherRepository.findAllByOrderByUserLastNameAscUserFirstNameAsc()
                : teacherRepository.findAllByUserDeletedAtIsNullOrderByUserLastNameAscUserFirstNameAsc();
        return teachers.stream().map(teacherMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public TeacherResponse findById(Long id) {
        return teacherMapper.toResponse(getTeacher(id));
    }

    @Transactional
    public TeacherResponse update(Long id, UpdateTeacherRequest request) {
        Teacher teacher = getTeacher(id);
        User user = teacher.getUser();
        if (!user.isActive()) {
            throw new ConflictException("No se puede modificar un profesor dado de baja");
        }
        String email = normalizeEmail(request.email());
        if (!email.equalsIgnoreCase(user.getEmail())) {
            validateEmailAvailable(email);
        }

        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(email);
        teacher.setPhone(normalizePhone(request.phone()));

        log.info("Profesor {} modificado", id);
        return teacherMapper.toResponse(teacher);
    }

    // Baja lógica: conserva el registro y, si ya estaba de baja, la fecha original
    @Transactional
    public void deactivate(Long id) {
        User user = getTeacher(id).getUser();
        if (user.isActive()) {
            user.setDeletedAt(Instant.now());
            log.info("Profesor {} dado de baja", id);
        }
    }

    private Teacher getTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un profesor con id " + id));
    }

    private void validateEmailAvailable(String email) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Ya existe un usuario registrado con ese email");
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        return phone == null || phone.isBlank() ? null : phone.trim();
    }
}
