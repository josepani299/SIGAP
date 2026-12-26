package com.sigap.backend.Teacher.Controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

import com.sigap.backend.Teacher.Entity.Teacher;
import com.sigap.backend.Teacher.Repository.TeacherRepository;
import com.sigap.backend.Users.Entity.Role;

import jakarta.persistence.EntityManager;

// Recorre HTTP, seguridad, servicio y base (H2 en memoria)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TeacherControllerIntegrationTest {

    private static final String URL = "/api/v1/teachers";
    private static final String VALID_BODY = """
            {"firstName":"Ana","lastName":"Gómez","email":"ana@sigap.test","password":"clave-de-prueba"}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TeacherRepository teacherRepository;
    @Autowired
    private EntityManager entityManager;

    @Test
    void adminCreatesTeacherWithoutExposingPassword() throws Exception {
        // Act
        mockMvc.perform(asAdmin(post(URL)).content(VALID_BODY))
                // Assert
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("ana@sigap.test"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.password").doesNotExist());
        Teacher saved = onlyTeacher();
        assertThat(saved.getUser().getRole()).isEqualTo(Role.PROFESOR);
        assertThat(saved.getUser().getPassword()).startsWith("$2");
    }

    @Test
    void duplicatedEmailReturnsConflict() throws Exception {
        // Arrange
        createTeacher();

        // Act + Assert
        mockMvc.perform(asAdmin(post(URL)).content(VALID_BODY.replace("ana@", "ANA@")))
                .andExpect(status().isConflict());
    }

    @Test
    void missingFieldsReturnReasons() throws Exception {
        mockMvc.perform(asAdmin(post(URL)).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.errors.email").value("El email es obligatorio"));
    }

    @Test
    void updatePersists() throws Exception {
        // Arrange
        Long id = createTeacher();

        // Act
        mockMvc.perform(asAdmin(put(URL + "/" + id)).content("""
                {"firstName":"Ana","lastName":"Suárez","email":"ana@sigap.test","phone":"3534000000"}
                """)).andExpect(status().isOk());

        // Assert
        assertThat(onlyTeacher().getUser().getLastName()).isEqualTo("Suárez");
        assertThat(onlyTeacher().getPhone()).isEqualTo("3534000000");
    }

    @Test
    void deactivatedTeacherIsKeptButNotListedAsActive() throws Exception {
        // Arrange
        Long id = createTeacher();

        // Act
        mockMvc.perform(asAdmin(delete(URL + "/" + id))).andExpect(status().isNoContent());

        // Assert
        assertThat(onlyTeacher().getUser().getDeletedAt()).isNotNull();
        mockMvc.perform(asAdmin(get(URL))).andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(asAdmin(get(URL)).param("includeInactive", "true"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].active").value(false));
    }

    @Test
    void unknownTeacherReturnsNotFound() throws Exception {
        mockMvc.perform(asAdmin(get(URL + "/999999"))).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ALUMNO", "PROFESOR"})
    void otherRolesAreForbidden(String role) throws Exception {
        mockMvc.perform(get(URL).with(user("test").roles(role)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value("Acceso no autorizado"));
        mockMvc.perform(post(URL).with(user("test").roles(role))
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void anonymousIsUnauthorized() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Usuario no autenticado"));
    }

    @Test
    void apiDocsIncludeTeachers() throws Exception {
        mockMvc.perform(asAdmin(get("/v3/api-docs")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/teachers']").exists());
    }

    private MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder request) {
        return request.with(user("admin").roles("ADMIN")).contentType(MediaType.APPLICATION_JSON);
    }

    private Long createTeacher() throws Exception {
        mockMvc.perform(asAdmin(post(URL)).content(VALID_BODY)).andExpect(status().isCreated());
        return onlyTeacher().getId();
    }

    // Vuelve a leer de la base para comprobar lo que quedó guardado
    private Teacher onlyTeacher() {
        entityManager.flush();
        entityManager.clear();
        return teacherRepository.findAll().getFirst();
    }
}
