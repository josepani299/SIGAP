package com.sigap.backend.Availability.Controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.sigap.backend.Availability.Entity.Availability;
import com.sigap.backend.Availability.Repository.AvailabilityRepository;
import com.sigap.backend.Teacher.Entity.Teacher;
import com.sigap.backend.Teacher.Repository.TeacherRepository;
import com.sigap.backend.Users.Entity.Role;
import com.sigap.backend.Users.Entity.User;
import com.sigap.backend.Users.Repository.UserRepository;

import jakarta.persistence.EntityManager;

// Recorre HTTP, seguridad, servicio y base (H2 en memoria)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AvailabilityControllerIntegrationTest {

    private static final String URL = "/api/v1/availabilities";
    private static final String ANA = "ana@sigap.test";
    private static final String LUIS = "luis@sigap.test";
    private static final String BODY = """
            {"dayOfWeek":"MONDAY","startTime":"14:00","endTime":"18:00"}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private AvailabilityRepository availabilityRepository;
    @Autowired
    private EntityManager entityManager;

    @BeforeEach
    void setUp() {
        saveTeacher(ANA);
        saveTeacher(LUIS);
    }

    @Test
    void teacherRegistersAndSeesOnlyOwnAvailability() throws Exception {
        // Act
        mockMvc.perform(as(ANA, post(URL)).content(BODY)).andExpect(status().isCreated());

        // Assert
        mockMvc.perform(as(ANA, get(URL)))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].dayOfWeek").value("MONDAY"))
                .andExpect(jsonPath("$[0].startTime").value("14:00"))
                .andExpect(jsonPath("$[0].endTime").value("18:00"));
        mockMvc.perform(as(LUIS, get(URL))).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void duplicatedIsRejectedOnlyForSameTeacher() throws Exception {
        // Arrange
        createForAna();

        // Act + Assert
        mockMvc.perform(as(ANA, post(URL)).content(BODY)).andExpect(status().isConflict());
        mockMvc.perform(as(LUIS, post(URL)).content(BODY)).andExpect(status().isCreated());
    }

    @Test
    void invalidRangeAndInvalidFormatAreRejected() throws Exception {
        mockMvc.perform(as(ANA, post(URL)).content(BODY.replace("18:00", "10:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("La hora de inicio debe ser anterior a la de finalización"));
        mockMvc.perform(as(ANA, post(URL)).content(BODY.replace("MONDAY", "LUNES")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Los datos enviados no tienen un formato válido"));
        mockMvc.perform(as(ANA, post(URL)).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.dayOfWeek").value("El día es obligatorio"));
    }

    @Test
    void anotherTeacherCannotModifyOrDelete() throws Exception {
        // Arrange
        Long id = createForAna();

        // Act + Assert
        mockMvc.perform(as(LUIS, put(URL + "/" + id)).content(BODY)).andExpect(status().isForbidden());
        mockMvc.perform(as(LUIS, delete(URL + "/" + id))).andExpect(status().isForbidden());
        assertThat(reload(id).getDeletedAt()).isNull();
    }

    @Test
    void updatePersists() throws Exception {
        // Arrange
        Long id = createForAna();

        // Act
        mockMvc.perform(as(ANA, put(URL + "/" + id)).content(BODY.replace("18:00", "20:00")))
                .andExpect(status().isOk());

        // Assert
        assertThat(reload(id).getEndTime()).hasToString("20:00");
    }

    @Test
    void deletedIsKeptInDatabaseAndCanBeLoadedAgain() throws Exception {
        // Arrange
        Long id = createForAna();

        // Act
        mockMvc.perform(as(ANA, delete(URL + "/" + id))).andExpect(status().isNoContent());

        // Assert
        assertThat(reload(id).getDeletedAt()).isNotNull();
        mockMvc.perform(as(ANA, get(URL))).andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(as(ANA, post(URL)).content(BODY)).andExpect(status().isCreated());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ALUMNO", "ADMIN"})
    void otherRolesAreForbidden(String role) throws Exception {
        mockMvc.perform(get(URL).with(user("test").roles(role))).andExpect(status().isForbidden());
    }

    @Test
    void anonymousIsUnauthorized() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    private MockHttpServletRequestBuilder as(String email, MockHttpServletRequestBuilder request) {
        return request.with(user(email).roles("PROFESOR")).contentType(MediaType.APPLICATION_JSON);
    }

    private Long createForAna() throws Exception {
        mockMvc.perform(as(ANA, post(URL)).content(BODY)).andExpect(status().isCreated());
        return availabilityRepository.findAll().getFirst().getId();
    }

    // Vuelve a leer de la base para comprobar lo que quedó guardado
    private Availability reload(Long id) {
        entityManager.flush();
        entityManager.clear();
        return availabilityRepository.findById(id).orElseThrow();
    }

    private void saveTeacher(String email) {
        User user = new User();
        user.setFirstName("Nombre");
        user.setLastName("Apellido");
        user.setEmail(email);
        user.setPassword("hash");
        user.setRole(Role.PROFESOR);
        Teacher teacher = new Teacher();
        teacher.setUser(userRepository.save(user));
        teacherRepository.save(teacher);
    }
}
