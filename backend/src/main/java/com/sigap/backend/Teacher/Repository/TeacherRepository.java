package com.sigap.backend.Teacher.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.stereotype.Repository;

import com.sigap.backend.Teacher.Entity.Teacher;

import jakarta.persistence.LockModeType;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    // Todos los profesores, incluidos los dados de baja
    @EntityGraph(attributePaths = "user")
    List<Teacher> findAllByOrderByUserLastNameAscUserFirstNameAsc();

    // Solo los activos: es la consulta que deben usar las reservas
    @EntityGraph(attributePaths = "user")
    List<Teacher> findAllByUserDeletedAtIsNullOrderByUserLastNameAscUserFirstNameAsc();

    Optional<Teacher> findByUserEmail(String email);

    // Igual que la anterior, pero bloquea la fila hasta que termina la transacción
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Teacher> findForUpdateByUserEmail(String email);
}
