package com.sigap.backend.Availability.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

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
import com.sigap.backend.Users.Entity.User;

@ExtendWith(MockitoExtension.class)
class AvailabilityServiceTest {

    private static final String EMAIL = "ana@sigap.test";

    @Mock
    private AvailabilityRepository availabilityRepository;
    @Mock
    private TeacherRepository teacherRepository;

    private AvailabilityService service;
    private Teacher teacher;

    @BeforeEach
    void setUp() {
        service = new AvailabilityService(availabilityRepository, teacherRepository, new AvailabilityMapper());
        teacher = teacher(1L);
    }

    // La franja existente es lunes de 14 a 18: estas no se superponen
    @ParameterizedTest
    @CsvSource({"MONDAY,12:00,14:00", "MONDAY,18:00,20:00", "TUESDAY,14:00,18:00"})
    void createAcceptsFreeRange(DayOfWeek day, LocalTime start, LocalTime end) {
        // Arrange
        authenticateTeacher();
        existing(availability(10L, teacher, DayOfWeek.MONDAY, "14:00", "18:00"));
        when(availabilityRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        // Act
        AvailabilityResponse response = service.create(EMAIL, new AvailabilityRequest(day, start, end));

        // Assert
        assertThat(response.dayOfWeek()).isEqualTo(day);
        assertThat(response.startTime()).isEqualTo(start);
    }

    // Duplicada, superpuesta en cada extremo, contenida y contenedora
    @ParameterizedTest
    @CsvSource({"14:00,18:00", "13:00,15:00", "17:00,19:00", "15:00,16:00", "13:00,19:00"})
    void createRejectsDuplicatedOrOverlappingRange(String start, String end) {
        // Arrange
        authenticateTeacher();
        existing(availability(10L, teacher, DayOfWeek.MONDAY, "14:00", "18:00"));

        // Act + Assert
        assertThatThrownBy(() -> service.create(EMAIL, request(start, end))).isInstanceOf(ConflictException.class);
        verify(availabilityRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({"18:00,14:00", "14:00,14:00", "14:30,16:00", "14:00,16:30"})
    void createRejectsInvalidRange(String start, String end) {
        // Arrange
        authenticateTeacher();

        // Act + Assert
        assertThatThrownBy(() -> service.create(EMAIL, request(start, end))).isInstanceOf(BadRequestException.class);
    }

    @Test
    void createRejectsInactiveTeacher() {
        // Arrange
        teacher.getUser().setDeletedAt(Instant.EPOCH);
        authenticateTeacher();

        // Act + Assert
        assertThatThrownBy(() -> service.create(EMAIL, request("14:00", "18:00")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void findOwnSortsByDayAndTime() {
        // Arrange
        when(teacherRepository.findByUserEmail(EMAIL)).thenReturn(Optional.of(teacher));
        existing(availability(1L, teacher, DayOfWeek.FRIDAY, "08:00", "10:00"),
                availability(2L, teacher, DayOfWeek.MONDAY, "16:00", "18:00"),
                availability(3L, teacher, DayOfWeek.MONDAY, "08:00", "10:00"));

        // Act
        List<AvailabilityResponse> result = service.findOwn(EMAIL);

        // Assert
        assertThat(result).extracting(AvailabilityResponse::id).containsExactly(3L, 2L, 1L);
    }

    @Test
    void updateIgnoresOverlapWithItself() {
        // Arrange
        authenticateTeacher();
        Availability own = availability(10L, teacher, DayOfWeek.MONDAY, "14:00", "18:00");
        when(availabilityRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(own));
        existing(own);

        // Act
        service.update(EMAIL, 10L, request("15:00", "19:00"));

        // Assert
        assertThat(own.getEndTime()).isEqualTo(LocalTime.of(19, 0));
    }

    @Test
    void updateAndDeleteRejectAnotherTeachersAvailability() {
        // Arrange
        authenticateTeacher();
        Availability other = availability(10L, teacher(2L), DayOfWeek.MONDAY, "14:00", "18:00");
        when(availabilityRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(other));

        // Act + Assert
        assertThatThrownBy(() -> service.update(EMAIL, 10L, request("15:00", "19:00")))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.delete(EMAIL, 10L)).isInstanceOf(AccessDeniedException.class);
        assertThat(other.getDeletedAt()).isNull();
    }

    @Test
    void deleteIsLogical() {
        // Arrange
        authenticateTeacher();
        Availability own = availability(10L, teacher, DayOfWeek.MONDAY, "14:00", "18:00");
        when(availabilityRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.of(own));

        // Act
        service.delete(EMAIL, 10L);

        // Assert
        assertThat(own.getDeletedAt()).isNotNull();
        verify(availabilityRepository, never()).delete(any());
    }

    @Test
    void deleteFailsWhenAvailabilityDoesNotExist() {
        // Arrange
        authenticateTeacher();
        when(availabilityRepository.findByIdAndDeletedAtIsNull(10L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> service.delete(EMAIL, 10L)).isInstanceOf(ResourceNotFoundException.class);
    }

    private void authenticateTeacher() {
        when(teacherRepository.findForUpdateByUserEmail(EMAIL)).thenReturn(Optional.of(teacher));
    }

    private void existing(Availability... availabilities) {
        when(availabilityRepository.findAllByTeacherIdAndDeletedAtIsNull(1L)).thenReturn(List.of(availabilities));
    }

    private AvailabilityRequest request(String start, String end) {
        return new AvailabilityRequest(DayOfWeek.MONDAY, LocalTime.parse(start), LocalTime.parse(end));
    }

    private Teacher teacher(Long id) {
        Teacher result = new Teacher();
        result.setId(id);
        result.setUser(new User());
        return result;
    }

    private Availability availability(Long id, Teacher owner, DayOfWeek day, String start, String end) {
        Availability result = new Availability();
        result.setId(id);
        result.setTeacher(owner);
        result.setDayOfWeek(day);
        result.setStartTime(LocalTime.parse(start));
        result.setEndTime(LocalTime.parse(end));
        return result;
    }
}
