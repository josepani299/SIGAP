package com.sigap.backend.Users.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

// Indica que esta clase representa una entidad que se guardará en la base de datos
@Entity

// Define el nombre de la tabla en PostgreSQL
@Table(name = "users")

// Genera automáticamente los métodos getters y setters
@Getter
@Setter
public class User {
     // Identificador único del usuario (clave primaria)
    @Id

    // Genera automáticamente el ID al guardar un nuevo usuario
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre del usuario (campo obligatorio)
    @Column(nullable = false)
    private String firstName;

    // Apellido del usuario (campo obligatorio)
    @Column(nullable = false)
    private String lastName;

    // Correo electrónico (obligatorio y único)
    @Column(nullable = false, unique = true)
    private String email;

    // Contraseña del usuario (se almacenará cifrada mediante BCrypt)
    @Column(nullable = false)
    private String password;

    // Rol del usuario: ALUMNO, PROFESOR o ADMIN
    // Se almacena como texto en la base de datos
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // Fecha de baja lógica: null indica que el usuario está activo
    private Instant deletedAt;

    public boolean isActive() {
        return deletedAt == null;
    }
}
