package com.sigap.backend.Availability.Entity;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalTime;

import com.sigap.backend.Teacher.Entity.Teacher;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

// Franja semanal de un profesor. Se repite todas las semanas y se reserva en clases de 1 hora
@Entity
@Table(name = "availabilities")
@Getter
@Setter
public class Availability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    // Fecha de baja lógica: null indica que la franja está vigente
    private Instant deletedAt;

    // Dos franjas consecutivas (14 a 16 y 16 a 18) no se superponen
    public boolean overlaps(DayOfWeek day, LocalTime start, LocalTime end) {
        return dayOfWeek == day && startTime.isBefore(end) && start.isBefore(endTime);
    }
}
