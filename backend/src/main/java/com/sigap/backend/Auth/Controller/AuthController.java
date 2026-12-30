package com.sigap.backend.Auth.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.sigap.backend.Auth.Service.interfaces.AuthService;
import com.sigap.backend.Auth.Dto.RegisterRequest;
import com.sigap.backend.Auth.Dto.RegisterResponse;
import com.sigap.backend.Auth.Dto.LoginRequest;
import com.sigap.backend.Auth.Dto.LoginResponse;
import com.sigap.backend.Auth.Security.JwtUtil;
import com.sigap.backend.Users.Entity.User;
import com.sigap.backend.Users.Repository.UserRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthService authService;

    // Registrar un nuevo alumno
    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity.ok(authService.register(request));
    }

    // Iniciar sesión
    @PostMapping("/login")
    public ResponseEntity<?> iniciarSesion(
            @Valid @RequestBody LoginRequest loginRequest) {

        User user = userRepository.findByEmail(
                loginRequest.getCorreoElectronico().toLowerCase(Locale.ROOT));

        // Un usuario dado de baja tampoco puede ingresar
        if (user == null || !user.isActive() || !passwordEncoder.matches(
                loginRequest.getContrasena(), user.getPassword())) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensajeError", "Credenciales inválidas"));
        }

        String rol = user.getRole().name();
        String token = jwtUtil.generarToken(user.getEmail(), rol);

        return ResponseEntity.ok(
                new LoginResponse(token, user.getEmail(), rol));
    }
}