package com.sigap.backend.Auth.Controller;

import com.sigap.backend.Auth.Dto.LoginRequest;
import com.sigap.backend.Auth.Dto.LoginResponse;
import com.sigap.backend.Auth.Security.JwtUtil;
import com.sigap.backend.Users.Entity.User;
import com.sigap.backend.Users.Repository.UserRepository;
import jakarta.validation.Valid;
import lombok.Data;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }
    
    @PostMapping("/login")
    public ResponseEntity<?> iniciarSesion(@Valid @RequestBody LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getCorreoElectronico());

        if (user == null || !passwordEncoder.matches(loginRequest.getContrasena(), user.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mensajeError", "Credenciales inválidas"));
        }

        // Cuando se agregue el campo `active` en User.java, colocamos esto:
        // if (!user.isActive()) {
        //     return ResponseEntity.status(HttpStatus.FORBIDDEN)
        //             .body(Map.of("mensajeError", "Usuario no habilitado. Contacte al administrador."));
        // }

        String rol = user.getRole().name();
        String token = jwtUtil.generarToken(user.getEmail(), rol);

        return ResponseEntity.ok(new LoginResponse(token, user.getEmail(), rol));
    }
}