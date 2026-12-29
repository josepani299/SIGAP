package com.sigap.backend.Student.Entity;
import com.sigap.backend.Users.Entity.User;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Indica que esta clase representa una entidad de la base de datos
@Entity

// Define el nombre de la tabla
@Table(name = "students")

// Genera automáticamente los métodos getters y setters
@Getter
@Setter
public class Student {
     // Identificador único del alumno (clave primaria)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Relación uno a uno con User
    // Cada alumno está asociado a un único usuario
    @OneToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;



}
