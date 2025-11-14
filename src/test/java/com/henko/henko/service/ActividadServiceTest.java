package com.henko.henko.service;

import com.henko.henko.domain.Actividad;
import com.henko.henko.exception.ActividadNotFoundException;
import com.henko.henko.exception.DuplicateResourceException;
import com.henko.henko.repository.ActividadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ActividadService - Tests Unitarios")
class ActividadServiceTest {

    @Mock
    private ActividadRepository actividadRepository;

    @InjectMocks
    private ActividadService actividadService;

    private Actividad actividad;

    @BeforeEach
    void setUp() {
        actividad = new Actividad("Reunión con cliente");
        actividad.setId(1);
    }

    @Test
    @DisplayName("Crear actividad - Éxito")
    void crearActividad_Success() {
        // Given
        when(actividadRepository.existsByNombre(anyString())).thenReturn(false);
        when(actividadRepository.save(any(Actividad.class))).thenReturn(actividad);

        // When
        Actividad result = actividadService.crearActividad("Reunión con cliente");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getNombre()).isEqualTo("Reunión con cliente");
        verify(actividadRepository, times(1)).existsByNombre("Reunión con cliente");
        verify(actividadRepository, times(1)).save(any(Actividad.class));
    }

    @Test
    @DisplayName("Crear actividad - Nombre duplicado - Lanza DuplicateResourceException")
    void crearActividad_DuplicateName_ThrowsException() {
        // Given
        when(actividadRepository.existsByNombre(anyString())).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> actividadService.crearActividad("Reunión con cliente"))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Ya existe una actividad con nombre");

        verify(actividadRepository, times(1)).existsByNombre("Reunión con cliente");
        verify(actividadRepository, never()).save(any(Actividad.class));
    }

    @Test
    @DisplayName("Obtener todas las actividades - Éxito")
    void obtenerActividades_Success() {
        // Given
        Actividad actividad2 = new Actividad("Capacitación interna");
        actividad2.setId(2);
        List<Actividad> actividades = Arrays.asList(actividad, actividad2);

        when(actividadRepository.findAll()).thenReturn(actividades);

        // When
        List<Actividad> result = actividadService.obtenerActividades();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(actividad, actividad2);
        verify(actividadRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Obtener actividad por ID - Éxito")
    void obtenerActividad_Success() {
        // Given
        when(actividadRepository.findById(1)).thenReturn(Optional.of(actividad));

        // When
        Actividad result = actividadService.obtenerActividad(1);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getNombre()).isEqualTo("Reunión con cliente");
        verify(actividadRepository, times(1)).findById(1);
    }

    @Test
    @DisplayName("Obtener actividad por ID - No encontrada - Lanza ActividadNotFoundException")
    void obtenerActividad_NotFound_ThrowsException() {
        // Given
        when(actividadRepository.findById(999)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> actividadService.obtenerActividad(999))
                .isInstanceOf(ActividadNotFoundException.class)
                .hasMessageContaining("No se encontró la actividad con ID: 999");

        verify(actividadRepository, times(1)).findById(999);
    }

    @Test
    @DisplayName("Actualizar actividad - Éxito")
    void actualizarActividad_Success() {
        // Given
        String nuevoNombre = "Reunión con cliente - Actualizada";
        when(actividadRepository.findById(1)).thenReturn(Optional.of(actividad));
        when(actividadRepository.existsByNombre(nuevoNombre)).thenReturn(false);
        when(actividadRepository.save(any(Actividad.class))).thenReturn(actividad);

        // When
        Actividad result = actividadService.actualizarActividad(1, nuevoNombre);

        // Then
        assertThat(result).isNotNull();
        verify(actividadRepository, times(1)).findById(1);
        verify(actividadRepository, times(1)).existsByNombre(nuevoNombre);
        verify(actividadRepository, times(1)).save(any(Actividad.class));
    }

    @Test
    @DisplayName("Actualizar actividad - Mantener mismo nombre - Éxito")
    void actualizarActividad_SameName_Success() {
        // Given
        String mismoNombre = "Reunión con cliente";
        when(actividadRepository.findById(1)).thenReturn(Optional.of(actividad));
        when(actividadRepository.save(any(Actividad.class))).thenReturn(actividad);

        // When
        Actividad result = actividadService.actualizarActividad(1, mismoNombre);

        // Then
        assertThat(result).isNotNull();
        verify(actividadRepository, times(1)).findById(1);
        verify(actividadRepository, never()).existsByNombre(anyString()); // No debe validar si es el mismo nombre
        verify(actividadRepository, times(1)).save(any(Actividad.class));
    }

    @Test
    @DisplayName("Actualizar actividad - Nombre duplicado - Lanza DuplicateResourceException")
    void actualizarActividad_DuplicateName_ThrowsException() {
        // Given
        String nombreDuplicado = "Capacitación interna";
        when(actividadRepository.findById(1)).thenReturn(Optional.of(actividad));
        when(actividadRepository.existsByNombre(nombreDuplicado)).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> actividadService.actualizarActividad(1, nombreDuplicado))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Ya existe una actividad con nombre");

        verify(actividadRepository, times(1)).findById(1);
        verify(actividadRepository, times(1)).existsByNombre(nombreDuplicado);
        verify(actividadRepository, never()).save(any(Actividad.class));
    }

    @Test
    @DisplayName("Actualizar actividad - ID no encontrado - Lanza ActividadNotFoundException")
    void actualizarActividad_NotFound_ThrowsException() {
        // Given
        when(actividadRepository.findById(999)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> actividadService.actualizarActividad(999, "Nuevo nombre"))
                .isInstanceOf(ActividadNotFoundException.class);

        verify(actividadRepository, times(1)).findById(999);
        verify(actividadRepository, never()).save(any(Actividad.class));
    }

    @Test
    @DisplayName("Eliminar actividad - Éxito")
    void eliminarActividad_Success() {
        // Given
        when(actividadRepository.findById(1)).thenReturn(Optional.of(actividad));
        doNothing().when(actividadRepository).delete(any(Actividad.class));

        // When
        actividadService.eliminarActividad(1);

        // Then
        verify(actividadRepository, times(1)).findById(1);
        verify(actividadRepository, times(1)).delete(actividad);
    }

    @Test
    @DisplayName("Eliminar actividad - ID no encontrado - Lanza ActividadNotFoundException")
    void eliminarActividad_NotFound_ThrowsException() {
        // Given
        when(actividadRepository.findById(999)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> actividadService.eliminarActividad(999))
                .isInstanceOf(ActividadNotFoundException.class);

        verify(actividadRepository, times(1)).findById(999);
        verify(actividadRepository, never()).delete(any(Actividad.class));
    }
}
