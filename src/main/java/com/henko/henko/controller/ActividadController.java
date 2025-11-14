package com.henko.henko.controller;

import com.henko.henko.domain.Actividad;
import com.henko.henko.dto.ActividadRequest;
import com.henko.henko.service.ActividadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/actividad")
public class ActividadController {

    @Autowired
    private ActividadService actividadService;

    @PostMapping
    public ResponseEntity<Actividad> crearActividad(@RequestBody ActividadRequest request) {

        Actividad actividad = actividadService.crearActividad(request.getNombre());

        return ResponseEntity.ok(actividad);

    }

    @GetMapping
    public ResponseEntity<List<Actividad>> obtenerActividades() {
        List<Actividad> actividades = actividadService.obtenerActividades();
        return ResponseEntity.ok(actividades);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Actividad> obtenerActividad(@PathVariable Integer id) {
        Actividad actividad = actividadService.obtenerActividad(id);
        return ResponseEntity.ok(actividad);
    }




}
