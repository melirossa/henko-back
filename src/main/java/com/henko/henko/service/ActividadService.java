package com.henko.henko.service;

import com.henko.henko.domain.Actividad;
import com.henko.henko.repository.ActividadRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActividadService {

    @Autowired
    private ActividadRepository actividadRepository;

    public Actividad crearActividad(String nombre) {

        Actividad nuevaActividad = new Actividad(nombre);
        Actividad actividadGuardada = actividadRepository.save(nuevaActividad);
        return actividadGuardada;

    }

    public List<Actividad> obtenerActividades() {
        return actividadRepository.findAll();
    }

    public Actividad obtenerActividad(Integer id) {
        return actividadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No existe la actividad"));
    }


}
