package com.sigap.backend.Student.Repository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sigap.backend.Student.Entity.Student;
// Indica que esta interfaz es un componente de acceso a datos
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Busca el perfil de alumno asociado a un usuario
    Student findByUserId(Long userId);

    // Comprueba si un usuario ya tiene un perfil de alumno
    boolean existsByUserId(Long userId);
}