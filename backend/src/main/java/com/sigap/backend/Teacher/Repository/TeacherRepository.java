package com.sigap.backend.Teacher.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sigap.backend.Teacher.Entity.Teacher;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    // Todos los profesores, incluidos los dados de baja
    @EntityGraph(attributePaths = "user")
    List<Teacher> findAllByOrderByUserLastNameAscUserFirstNameAsc();

    // Solo los activos: es la consulta que deben usar las reservas
    @EntityGraph(attributePaths = "user")
    List<Teacher> findAllByUserDeletedAtIsNullOrderByUserLastNameAscUserFirstNameAsc();
}
