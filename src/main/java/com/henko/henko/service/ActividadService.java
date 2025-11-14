package com.henko.henko.service;

import com.henko.henko.domain.Actividad;
import com.henko.henko.exception.ActividadNotFoundException;
import com.henko.henko.exception.DuplicateResourceException;
import com.henko.henko.repository.ActividadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActividadService {

    private final ActividadRepository actividadRepository;

    @Transactional
    public Actividad crearActividad(String nombre) {
        // Validar que no exista una actividad con el mismo nombre
        if (actividadRepository.existsByNombre(nombre)) {
            throw new DuplicateResourceException("una actividad", "nombre", nombre);
        }

        Actividad nuevaActividad = new Actividad(nombre);
        return actividadRepository.save(nuevaActividad);
    }

    @Transactional(readOnly = true)
    public List<Actividad> obtenerActividades() {
        return actividadRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Actividad obtenerActividad(Integer id) {
        return actividadRepository.findById(id)
                .orElseThrow(() -> new ActividadNotFoundException(id));
    }

    @Transactional
    public Actividad actualizarActividad(Integer id, String nombre) {
        Actividad actividad = obtenerActividad(id);

        // Si el nombre cambió, validar que no esté duplicado
        if (!actividad.getNombre().equals(nombre)) {
            if (actividadRepository.existsByNombre(nombre)) {
                throw new DuplicateResourceException("una actividad", "nombre", nombre);
            }
        }

        actividad.setNombre(nombre);
        return actividadRepository.save(actividad);
    }

    @Transactional
    public void eliminarActividad(Integer id) {
        Actividad actividad = obtenerActividad(id);
        actividadRepository.delete(actividad);
    }
}
