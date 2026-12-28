package com.sigap.backend.Teacher.Service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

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

@ExtendWith(MockitoExtension.class)
class TeacherServiceTest {

    @Mock
    private TeacherRepository teacherRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    private TeacherService service;

    @BeforeEach
    void setUp() {
        service = new TeacherService(teacherRepository, userRepository, passwordEncoder, new TeacherMapper());
    }

    @Test
    void createAssignsTeacherRoleAndEncodesPassword() {
        // Arrange
        when(passwordEncoder.encode("clave-de-prueba")).thenReturn("hash");
        when(userRepository.save(any())).thenAnswer(call -> call.getArgument(0));
        when(teacherRepository.save(any())).thenAnswer(call -> call.getArgument(0));

        // Act
        TeacherResponse response = service.create(createRequest("clave-de-prueba"));

        // Assert
        ArgumentCaptor<User> user = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(user.capture());
        assertThat(user.getValue().getRole()).isEqualTo(Role.PROFESOR);
        assertThat(user.getValue().getPassword()).isEqualTo("hash");
        assertThat(response.email()).isEqualTo("ana@sigap.test");
        assertThat(response.active()).isTrue();
    }

    @Test
    void createFailsWhenEmailExists() {
        // Arrange
        when(userRepository.existsByEmailIgnoreCase("ana@sigap.test")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> service.create(createRequest("clave-de-prueba")))
                .isInstanceOf(ConflictException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void createFailsWhenPasswordExceedsBcryptLimit() {
        // Arrange: 40 caracteres, pero 80 bytes
        CreateTeacherRequest request = createRequest("ñ".repeat(40));

        // Act + Assert
        assertThatThrownBy(() -> service.create(request)).isInstanceOf(BadRequestException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void findAllReturnsOnlyActiveByDefault() {
        // Arrange
        when(teacherRepository.findAllByUserDeletedAtIsNullOrderByUserLastNameAscUserFirstNameAsc())
                .thenReturn(List.of(teacher(null)));

        // Act
        List<TeacherResponse> result = service.findAll(false);

        // Assert
        assertThat(result).singleElement().satisfies(t -> assertThat(t.active()).isTrue());
        verify(teacherRepository, never()).findAllByOrderByUserLastNameAscUserFirstNameAsc();
    }

    @Test
    void findByIdFailsWhenTeacherDoesNotExist() {
        // Arrange
        when(teacherRepository.findById(9L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> service.findById(9L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateChangesDataAndAllowsKeepingEmail() {
        // Arrange
        Teacher teacher = teacher(null);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));

        // Act
        TeacherResponse response = service.update(1L, updateRequest("ana@sigap.test"));

        // Assert
        assertThat(response.lastName()).isEqualTo("Suárez");
        assertThat(teacher.getPhone()).isEqualTo("3534000000");
        verify(userRepository, never()).existsByEmailIgnoreCase(any());
    }

    @Test
    void updateFailsWhenNewEmailBelongsToAnotherUser() {
        // Arrange
        Teacher teacher = teacher(null);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));
        when(userRepository.existsByEmailIgnoreCase("otro@sigap.test")).thenReturn(true);

        // Act + Assert
        assertThatThrownBy(() -> service.update(1L, updateRequest("otro@sigap.test")))
                .isInstanceOf(ConflictException.class);
        assertThat(teacher.getUser().getEmail()).isEqualTo("ana@sigap.test");
    }

    @Test
    void updateFailsWhenTeacherIsInactive() {
        // Arrange
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher(Instant.EPOCH)));

        // Act + Assert
        assertThatThrownBy(() -> service.update(1L, updateRequest("ana@sigap.test")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void deactivateMarksUserWithoutDeleting() {
        // Arrange
        Teacher teacher = teacher(null);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));

        // Act
        service.deactivate(1L);

        // Assert
        assertThat(teacher.getUser().isActive()).isFalse();
        verify(teacherRepository, never()).delete(any());
        verify(userRepository, never()).delete(any());
    }

    @Test
    void deactivateKeepsOriginalDateWhenAlreadyInactive() {
        // Arrange
        Teacher teacher = teacher(Instant.EPOCH);
        when(teacherRepository.findById(1L)).thenReturn(Optional.of(teacher));

        // Act
        service.deactivate(1L);

        // Assert
        assertThat(teacher.getUser().getDeletedAt()).isEqualTo(Instant.EPOCH);
    }

    private CreateTeacherRequest createRequest(String password) {
        return new CreateTeacherRequest("Ana", "Gómez", "Ana@SIGAP.test", password, null);
    }

    private UpdateTeacherRequest updateRequest(String email) {
        return new UpdateTeacherRequest("Ana", "Suárez", email, "3534000000");
    }

    private Teacher teacher(Instant deletedAt) {
        User user = new User();
        user.setFirstName("Ana");
        user.setLastName("Gómez");
        user.setEmail("ana@sigap.test");
        user.setRole(Role.PROFESOR);
        user.setDeletedAt(deletedAt);
        Teacher teacher = new Teacher();
        teacher.setId(1L);
        teacher.setUser(user);
        return teacher;
    }
}
