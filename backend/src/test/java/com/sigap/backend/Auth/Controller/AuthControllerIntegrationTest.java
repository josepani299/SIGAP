package com.sigap.backend.Auth.Controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;
import com.sigap.backend.Student.Repository.StudentRepository;
import com.sigap.backend.Users.Entity.Role;
import com.sigap.backend.Users.Entity.User;
import com.sigap.backend.Users.Repository.UserRepository;

// Registro, inicio de sesión y uso real del token (H2 en memoria)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthControllerIntegrationTest {

    private static final String PASSWORD = "clave-de-prueba";
    private static final String REGISTER_BODY = """
            {"firstName":"Leo","lastName":"Paz","email":"leo@sigap.test","password":"clave-de-prueba","role":"ADMIN"}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void publicRegistrationAlwaysCreatesStudent() throws Exception {
        // Act
        register().andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());

        // Assert
        User saved = userRepository.findByEmail("leo@sigap.test");
        assertThat(saved.getRole()).isEqualTo(Role.ALUMNO);
        assertThat(saved.getPassword()).startsWith("$2");
        assertThat(studentRepository.existsByUserId(saved.getId())).isTrue();
    }

    @Test
    void duplicatedEmailReturnsConflict() throws Exception {
        // Arrange
        register();

        // Act + Assert
        register().andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("El correo ya está registrado"));
    }

    @Test
    void invalidRegistrationReturnsReasons() throws Exception {
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").value("El correo es obligatorio"));
    }

    @Test
    void adminTokenGivesAccessToTeachers() throws Exception {
        // Arrange
        createUser(Role.ADMIN, null);

        // Act
        String token = tokenOf(login("Usuario@sigap.test", PASSWORD));

        // Assert
        mockMvc.perform(get("/api/v1/teachers").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/v1/availabilities").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void studentTokenCannotManageTeachers() throws Exception {
        // Arrange
        register();

        // Act
        String token = tokenOf(login("leo@sigap.test", PASSWORD));

        // Assert
        mockMvc.perform(get("/api/v1/teachers").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        // Arrange
        createUser(Role.ADMIN, null);

        // Act + Assert
        login("usuario@sigap.test", "otra-clave").andExpect(status().isUnauthorized());
    }

    @Test
    void deactivatedUserCannotLogIn() throws Exception {
        // Arrange
        createUser(Role.PROFESOR, Instant.now());

        // Act + Assert
        login("usuario@sigap.test", PASSWORD).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidTokenIsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/teachers").header("Authorization", "Bearer token-falso"))
                .andExpect(status().isUnauthorized());
    }

    private ResultActions register() throws Exception {
        return mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(REGISTER_BODY));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"correoElectronico\":\"%s\",\"contrasena\":\"%s\"}".formatted(email, password)));
    }

    private String tokenOf(ResultActions login) throws Exception {
        String body = login.andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.tokenAcceso");
    }

    private void createUser(Role role, Instant deletedAt) {
        User user = new User();
        user.setFirstName("Usuario");
        user.setLastName("Prueba");
        user.setEmail("usuario@sigap.test");
        user.setPassword(passwordEncoder.encode(PASSWORD));
        user.setRole(role);
        user.setDeletedAt(deletedAt);
        userRepository.save(user);
    }
}
