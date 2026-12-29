package com.sigap.backend.Users.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

// Representa la entidad de usuarios en la base de datos
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    // Identificador único del usuario
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre del usuario
    @Column(nullable = false)
    private String firstName;

    // Apellido del usuario
    @Column(nullable = false)
    private String lastName;

    // Correo electrónico único y obligatorio
    @Column(nullable = false, unique = true)
    private String email;

    // Contraseña almacenada de forma cifrada
    @Column(nullable = false)
    private String password;

    // Rol del usuario: ALUMNO, PROFESOR o ADMIN
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Fecha de baja lógica: null indica que el usuario está activo
    private Instant deletedAt;

    // Comprueba si el usuario está activo
    public boolean isActive() {
        return deletedAt == null;
    }
}
