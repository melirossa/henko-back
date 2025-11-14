package com.henko.henko.controller;

import com.henko.henko.domain.Actividad;
import com.henko.henko.dto.ActividadRequest;
import com.henko.henko.dto.ActividadResponse;
import com.henko.henko.service.ActividadService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/actividad")
@RequiredArgsConstructor
public class ActividadController {

    private final ActividadService actividadService;

    @PostMapping
    public ResponseEntity<ActividadResponse> crearActividad(@Valid @RequestBody ActividadRequest request) {
        Actividad actividad = actividadService.crearActividad(request.getNombre());
        ActividadResponse response = ActividadResponse.fromEntity(actividad);

        // Crear URI con Location header
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(actividad.getId())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ActividadResponse>> obtenerActividades() {
        List<Actividad> actividades = actividadService.obtenerActividades();
        List<ActividadResponse> responses = actividades.stream()
                .map(ActividadResponse::fromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ActividadResponse> obtenerActividad(@PathVariable Integer id) {
        Actividad actividad = actividadService.obtenerActividad(id);
        ActividadResponse response = ActividadResponse.fromEntity(actividad);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActividadResponse> actualizarActividad(
            @PathVariable Integer id,
            @Valid @RequestBody ActividadRequest request) {
        Actividad actividad = actividadService.actualizarActividad(id, request.getNombre());
        ActividadResponse response = ActividadResponse.fromEntity(actividad);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarActividad(@PathVariable Integer id) {
        actividadService.eliminarActividad(id);
        return ResponseEntity.noContent().build();
    }
}
