package com.sigap.backend.Teacher.Controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.sigap.backend.Teacher.Dto.CreateTeacherRequest;
import com.sigap.backend.Teacher.Dto.TeacherResponse;
import com.sigap.backend.Teacher.Dto.UpdateTeacherRequest;
import com.sigap.backend.Teacher.Service.TeacherService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// El acceso exclusivo para ADMIN se define en SecurityConfig
@RestController
@RequestMapping("/api/v1/teachers")
@RequiredArgsConstructor
@Tag(name = "Profesores", description = "Gestión de profesores (solo administradores)")
@ApiResponse(responseCode = "401", description = "Usuario no autenticado")
@ApiResponse(responseCode = "403", description = "Acceso no autorizado")
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    @Operation(summary = "Registrar un profesor")
    @ApiResponse(responseCode = "201", description = "Profesor registrado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "409", description = "Email ya registrado")
    public ResponseEntity<TeacherResponse> create(@Valid @RequestBody CreateTeacherRequest request) {
        TeacherResponse response = teacherService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/teachers/" + response.id())).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar profesores", description = "Por defecto devuelve solo los activos")
    @ApiResponse(responseCode = "200", description = "Listado de profesores")
    public List<TeacherResponse> findAll(@RequestParam(defaultValue = "false") boolean includeInactive) {
        return teacherService.findAll(includeInactive);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar un profesor")
    @ApiResponse(responseCode = "200", description = "Profesor encontrado")
    @ApiResponse(responseCode = "404", description = "Profesor inexistente")
    public TeacherResponse findById(@PathVariable Long id) {
        return teacherService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modificar un profesor")
    @ApiResponse(responseCode = "200", description = "Profesor modificado")
    @ApiResponse(responseCode = "400", description = "Datos inválidos")
    @ApiResponse(responseCode = "404", description = "Profesor inexistente")
    @ApiResponse(responseCode = "409", description = "Email ya registrado o profesor dado de baja")
    public TeacherResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTeacherRequest request) {
        return teacherService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Dar de baja un profesor", description = "Baja lógica: conserva el historial")
    @ApiResponse(responseCode = "204", description = "Profesor dado de baja")
    @ApiResponse(responseCode = "404", description = "Profesor inexistente")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        teacherService.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
