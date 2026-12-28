package com.sigap.backend.Availability.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.sigap.backend.Availability.Dto.AvailabilityRequest;
import com.sigap.backend.Availability.Dto.AvailabilityResponse;
import com.sigap.backend.Availability.Entity.Availability;
import com.sigap.backend.Availability.Mapper.AvailabilityMapper;
import com.sigap.backend.Availability.Repository.AvailabilityRepository;
import com.sigap.backend.Exceptions.BadRequestException;
import com.sigap.backend.Exceptions.ConflictException;
import com.sigap.backend.Exceptions.ResourceNotFoundException;
import com.sigap.backend.Teacher.Entity.Teacher;
import com.sigap.backend.Teacher.Repository.TeacherRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// Cada profesor se identifica por el email del usuario autenticado
@Slf4j
@Service
@RequiredArgsConstructor
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final TeacherRepository teacherRepository;
    private final AvailabilityMapper availabilityMapper;

    @Transactional
    public AvailabilityResponse create(String teacherEmail, AvailabilityRequest request) {
        Teacher teacher = getActiveTeacherForUpdate(teacherEmail);
        validateTimeRange(request);
        validateNoOverlap(teacher.getId(), null, request);

        Availability availability = new Availability();
        availability.setTeacher(teacher);
        applyRequest(availability, request);
        Availability saved = availabilityRepository.save(availability);

        log.info("Disponibilidad {} registrada para el profesor {}", saved.getId(), teacher.getId());
        return availabilityMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> findOwn(String teacherEmail) {
        Teacher teacher = teacherRepository.findByUserEmail(teacherEmail)
                .orElseThrow(this::teacherNotFound);
        return availabilityRepository.findAllByTeacherIdAndDeletedAtIsNull(teacher.getId()).stream()
                .sorted(Comparator.comparing(Availability::getDayOfWeek).thenComparing(Availability::getStartTime))
                .map(availabilityMapper::toResponse)
                .toList();
    }

    // TODO HU-009: rechazar si deja afuera una reserva vigente
    @Transactional
    public AvailabilityResponse update(String teacherEmail, Long id, AvailabilityRequest request) {
        Teacher teacher = getActiveTeacherForUpdate(teacherEmail);
        Availability availability = getOwnAvailability(id, teacher);
        validateTimeRange(request);
        validateNoOverlap(teacher.getId(), id, request);

        applyRequest(availability, request);
        log.info("Disponibilidad {} modificada", id);
        return availabilityMapper.toResponse(availability);
    }

    // TODO HU-009: rechazar si hay una reserva vigente en esta franja
    @Transactional
    public void delete(String teacherEmail, Long id) {
        Teacher teacher = getActiveTeacherForUpdate(teacherEmail);
        getOwnAvailability(id, teacher).setDeletedAt(Instant.now());
        log.info("Disponibilidad {} eliminada", id);
    }

    // Bloquea al profesor para que dos pedidos simultáneos no carguen la misma franja
    private Teacher getActiveTeacherForUpdate(String email) {
        Teacher teacher = teacherRepository.findForUpdateByUserEmail(email)
                .orElseThrow(this::teacherNotFound);
        if (!teacher.getUser().isActive()) {
            throw new ConflictException("El profesor está dado de baja");
        }
        return teacher;
    }

    private Availability getOwnAvailability(Long id, Teacher teacher) {
        Availability availability = availabilityRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una disponibilidad con id " + id));
        if (!availability.getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("La disponibilidad pertenece a otro profesor");
        }
        return availability;
    }

    private void validateTimeRange(AvailabilityRequest request) {
        if (!request.startTime().isBefore(request.endTime())) {
            throw new BadRequestException("La hora de inicio debe ser anterior a la de finalización");
        }
        if (request.startTime().getMinute() != 0 || request.endTime().getMinute() != 0) {
            throw new BadRequestException("Los horarios deben ser en horas completas, por ejemplo 14:00");
        }
    }

    private void validateNoOverlap(Long teacherId, Long excludedId, AvailabilityRequest request) {
        boolean overlaps = availabilityRepository.findAllByTeacherIdAndDeletedAtIsNull(teacherId).stream()
                .filter(existing -> !existing.getId().equals(excludedId))
                .anyMatch(existing -> existing.overlaps(
                        request.dayOfWeek(), request.startTime(), request.endTime()));
        if (overlaps) {
            throw new ConflictException("Ya hay una disponibilidad cargada en ese horario");
        }
    }

    private void applyRequest(Availability availability, AvailabilityRequest request) {
        availability.setDayOfWeek(request.dayOfWeek());
        availability.setStartTime(request.startTime());
        availability.setEndTime(request.endTime());
    }

    private ResourceNotFoundException teacherNotFound() {
        return new ResourceNotFoundException("El usuario no tiene un perfil de profesor");
    }
}
