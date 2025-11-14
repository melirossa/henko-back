package com.henko.henko.dto;

import com.henko.henko.domain.Actividad;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ActividadResponse {

    private Integer id;
    private String nombre;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor para mapear desde la entidad
    public ActividadResponse(Actividad actividad) {
        this.id = actividad.getId();
        this.nombre = actividad.getNombre();
        this.createdAt = actividad.getCreatedAt();
        this.updatedAt = actividad.getUpdatedAt();
    }

    // Método estático para mapear desde entidad
    public static ActividadResponse fromEntity(Actividad actividad) {
        return new ActividadResponse(actividad);
    }
}
