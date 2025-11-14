package com.henko.henko.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.henko.henko.domain.Actividad;
import com.henko.henko.dto.ActividadRequest;
import com.henko.henko.exception.ActividadNotFoundException;
import com.henko.henko.exception.DuplicateResourceException;
import com.henko.henko.service.ActividadService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ActividadController.class)
@DisplayName("ActividadController - Tests con MockMvc")
class ActividadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ActividadService actividadService;

    private Actividad actividad;
    private ActividadRequest actividadRequest;

    @BeforeEach
    void setUp() {
        actividad = new Actividad("Reunión con cliente");
        actividad.setId(1);

        actividadRequest = new ActividadRequest("Reunión con cliente");
    }

    @Test
    @DisplayName("POST /actividad - Crear actividad - Éxito (201 Created)")
    void crearActividad_Success() throws Exception {
        // Given
        when(actividadService.crearActividad(anyString())).thenReturn(actividad);

        // When/Then
        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actividadRequest)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(header().string("Location", containsString("/actividad/1")))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Reunión con cliente"));

        verify(actividadService, times(1)).crearActividad("Reunión con cliente");
    }

    @Test
    @DisplayName("POST /actividad - Validación fallida - Nombre vacío (400 Bad Request)")
    void crearActividad_EmptyName_BadRequest() throws Exception {
        // Given
        ActividadRequest invalidRequest = new ActividadRequest("");

        // When/Then
        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));

        verify(actividadService, never()).crearActividad(anyString());
    }

    @Test
    @DisplayName("POST /actividad - Validación fallida - Nombre muy corto (400 Bad Request)")
    void crearActividad_ShortName_BadRequest() throws Exception {
        // Given
        ActividadRequest invalidRequest = new ActividadRequest("AB");

        // When/Then
        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(actividadService, never()).crearActividad(anyString());
    }

    @Test
    @DisplayName("POST /actividad - Nombre duplicado (409 Conflict)")
    void crearActividad_DuplicateName_Conflict() throws Exception {
        // Given
        when(actividadService.crearActividad(anyString()))
                .thenThrow(new DuplicateResourceException("una actividad", "nombre", "Reunión con cliente"));

        // When/Then
        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actividadRequest)))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(containsString("Ya existe")));

        verify(actividadService, times(1)).crearActividad("Reunión con cliente");
    }

    @Test
    @DisplayName("GET /actividad - Listar todas las actividades - Éxito (200 OK)")
    void obtenerActividades_Success() throws Exception {
        // Given
        Actividad actividad2 = new Actividad("Capacitación interna");
        actividad2.setId(2);
        List<Actividad> actividades = Arrays.asList(actividad, actividad2);

        when(actividadService.obtenerActividades()).thenReturn(actividades);

        // When/Then
        mockMvc.perform(get("/actividad")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nombre").value("Reunión con cliente"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].nombre").value("Capacitación interna"));

        verify(actividadService, times(1)).obtenerActividades();
    }

    @Test
    @DisplayName("GET /actividad/{id} - Obtener actividad por ID - Éxito (200 OK)")
    void obtenerActividad_Success() throws Exception {
        // Given
        when(actividadService.obtenerActividad(1)).thenReturn(actividad);

        // When/Then
        mockMvc.perform(get("/actividad/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Reunión con cliente"));

        verify(actividadService, times(1)).obtenerActividad(1);
    }

    @Test
    @DisplayName("GET /actividad/{id} - Actividad no encontrada (404 Not Found)")
    void obtenerActividad_NotFound() throws Exception {
        // Given
        when(actividadService.obtenerActividad(999))
                .thenThrow(new ActividadNotFoundException(999));

        // When/Then
        mockMvc.perform(get("/actividad/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value(containsString("No se encontró")));

        verify(actividadService, times(1)).obtenerActividad(999);
    }

    @Test
    @DisplayName("PUT /actividad/{id} - Actualizar actividad - Éxito (200 OK)")
    void actualizarActividad_Success() throws Exception {
        // Given
        ActividadRequest updateRequest = new ActividadRequest("Reunión con cliente - Actualizada");
        Actividad actividadActualizada = new Actividad("Reunión con cliente - Actualizada");
        actividadActualizada.setId(1);

        when(actividadService.actualizarActividad(anyInt(), anyString())).thenReturn(actividadActualizada);

        // When/Then
        mockMvc.perform(put("/actividad/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Reunión con cliente - Actualizada"));

        verify(actividadService, times(1)).actualizarActividad(1, "Reunión con cliente - Actualizada");
    }

    @Test
    @DisplayName("PUT /actividad/{id} - Nombre duplicado (409 Conflict)")
    void actualizarActividad_DuplicateName_Conflict() throws Exception {
        // Given
        ActividadRequest updateRequest = new ActividadRequest("Capacitación interna");
        when(actividadService.actualizarActividad(anyInt(), anyString()))
                .thenThrow(new DuplicateResourceException("una actividad", "nombre", "Capacitación interna"));

        // When/Then
        mockMvc.perform(put("/actividad/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        verify(actividadService, times(1)).actualizarActividad(1, "Capacitación interna");
    }

    @Test
    @DisplayName("PUT /actividad/{id} - Actividad no encontrada (404 Not Found)")
    void actualizarActividad_NotFound() throws Exception {
        // Given
        ActividadRequest updateRequest = new ActividadRequest("Nuevo nombre");
        when(actividadService.actualizarActividad(anyInt(), anyString()))
                .thenThrow(new ActividadNotFoundException(999));

        // When/Then
        mockMvc.perform(put("/actividad/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(actividadService, times(1)).actualizarActividad(999, "Nuevo nombre");
    }

    @Test
    @DisplayName("DELETE /actividad/{id} - Eliminar actividad - Éxito (204 No Content)")
    void eliminarActividad_Success() throws Exception {
        // Given
        doNothing().when(actividadService).eliminarActividad(1);

        // When/Then
        mockMvc.perform(delete("/actividad/1")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(actividadService, times(1)).eliminarActividad(1);
    }

    @Test
    @DisplayName("DELETE /actividad/{id} - Actividad no encontrada (404 Not Found)")
    void eliminarActividad_NotFound() throws Exception {
        // Given
        doThrow(new ActividadNotFoundException(999)).when(actividadService).eliminarActividad(999);

        // When/Then
        mockMvc.perform(delete("/actividad/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(actividadService, times(1)).eliminarActividad(999);
    }
}
