package com.sigap.backend.Availability.Controller;

import java.security.Principal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.sigap.backend.Availability.Dto.AvailabilityRequest;
import com.sigap.backend.Availability.Dto.AvailabilityResponse;
import com.sigap.backend.Availability.Service.AvailabilityService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// El acceso exclusivo para PROFESOR se define en SecurityConfig
@RestController
@RequestMapping("/api/v1/availabilities")
@RequiredArgsConstructor
@Tag(name = "Disponibilidad", description = "Horarios semanales del profesor autenticado")
@ApiResponse(responseCode = "401", description = "Usuario no autenticado")
@ApiResponse(responseCode = "403", description = "Acceso no autorizado")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una franja semanal", description = "Horarios en horas completas")
    @ApiResponse(responseCode = "201", description = "Disponibilidad registrada")
    @ApiResponse(responseCode = "400", description = "Datos o rango horario inválidos")
    @ApiResponse(responseCode = "409", description = "Franja superpuesta o profesor dado de baja")
    public AvailabilityResponse create(Principal principal, @Valid @RequestBody AvailabilityRequest request) {
        return availabilityService.create(principal.getName(), request);
    }

    @GetMapping
    @Operation(summary = "Consultar mis horarios cargados")
    @ApiResponse(responseCode = "200", description = "Horarios ordenados por día y hora")
    public List<AvailabilityResponse> findOwn(Principal principal) {
        return availabilityService.findOwn(principal.getName());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modificar una franja propia")
    @ApiResponse(responseCode = "200", description = "Disponibilidad modificada")
    @ApiResponse(responseCode = "400", description = "Datos o rango horario inválidos")
    @ApiResponse(responseCode = "404", description = "Disponibilidad inexistente")
    @ApiResponse(responseCode = "409", description = "Franja superpuesta o profesor dado de baja")
    public AvailabilityResponse update(Principal principal, @PathVariable Long id,
            @Valid @RequestBody AvailabilityRequest request) {
        return availabilityService.update(principal.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar una franja propia", description = "Baja lógica")
    @ApiResponse(responseCode = "204", description = "Disponibilidad eliminada")
    @ApiResponse(responseCode = "404", description = "Disponibilidad inexistente")
    @ApiResponse(responseCode = "409", description = "Profesor dado de baja")
    public void delete(Principal principal, @PathVariable Long id) {
        availabilityService.delete(principal.getName(), id);
    }
}
