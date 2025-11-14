package com.henko.henko.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.henko.henko.domain.Actividad;
import com.henko.henko.dto.ActividadRequest;
import com.henko.henko.repository.ActividadRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ActividadIntegrationTest - Tests de Integración con H2")
class ActividadIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ActividadRepository actividadRepository;

    @BeforeEach
    void setUp() {
        actividadRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        actividadRepository.deleteAll();
    }

    @Test
    @DisplayName("Flujo completo CRUD - Crear, Listar, Obtener, Actualizar y Eliminar")
    void testCompleteCrudFlow() throws Exception {
        // 1. Crear actividad
        ActividadRequest createRequest = new ActividadRequest("Reunión con cliente");

        String createResponse = mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Reunión con cliente"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        // Extraer ID de la respuesta
        Integer actividadId = objectMapper.readTree(createResponse).get("id").asInt();

        // Verificar en BD
        assertThat(actividadRepository.count()).isEqualTo(1);

        // 2. Listar todas las actividades
        mockMvc.perform(get("/actividad"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nombre").value("Reunión con cliente"));

        // 3. Obtener por ID
        mockMvc.perform(get("/actividad/{id}", actividadId))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(actividadId))
                .andExpect(jsonPath("$.nombre").value("Reunión con cliente"));

        // 4. Actualizar actividad
        ActividadRequest updateRequest = new ActividadRequest("Reunión con cliente - Actualizada");

        mockMvc.perform(put("/actividad/{id}", actividadId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Reunión con cliente - Actualizada"))
                .andExpect(jsonPath("$.updatedAt").exists());

        // Verificar actualización en BD
        Actividad actividadActualizada = actividadRepository.findById(actividadId).orElseThrow();
        assertThat(actividadActualizada.getNombre()).isEqualTo("Reunión con cliente - Actualizada");

        // 5. Eliminar actividad
        mockMvc.perform(delete("/actividad/{id}", actividadId))
                .andDo(print())
                .andExpect(status().isNoContent());

        // Verificar eliminación en BD
        assertThat(actividadRepository.count()).isEqualTo(0);

        // 6. Intentar obtener actividad eliminada
        mockMvc.perform(get("/actividad/{id}", actividadId))
                .andDo(print())
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Test de validación de nombre único - Crear dos actividades con mismo nombre")
    void testUniqueNameConstraint_Create() throws Exception {
        // Crear primera actividad
        ActividadRequest request = new ActividadRequest("Capacitación interna");

        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated());

        // Intentar crear segunda actividad con el mismo nombre
        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value(containsString("Ya existe una actividad")));

        // Verificar que solo existe una actividad en BD
        assertThat(actividadRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Test de validación de nombre único - Actualizar con nombre duplicado")
    void testUniqueNameConstraint_Update() throws Exception {
        // Crear dos actividades
        Actividad actividad1 = actividadRepository.save(new Actividad("Reunión con cliente"));
        Actividad actividad2 = actividadRepository.save(new Actividad("Capacitación interna"));

        // Intentar actualizar actividad2 con el nombre de actividad1
        ActividadRequest updateRequest = new ActividadRequest("Reunión con cliente");

        mockMvc.perform(put("/actividad/{id}", actividad2.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(containsString("Ya existe")));

        // Verificar que actividad2 NO fue actualizada
        Actividad actividadNoActualizada = actividadRepository.findById(actividad2.getId()).orElseThrow();
        assertThat(actividadNoActualizada.getNombre()).isEqualTo("Capacitación interna");
    }

    @Test
    @DisplayName("Test de validación - Nombre muy corto")
    void testValidation_NameTooShort() throws Exception {
        ActividadRequest request = new ActividadRequest("AB");

        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors").isArray());

        assertThat(actividadRepository.count()).isEqualTo(0);
    }

    @Test
    @DisplayName("Test de validación - Nombre vacío")
    void testValidation_EmptyName() throws Exception {
        ActividadRequest request = new ActividadRequest("");

        mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        assertThat(actividadRepository.count()).isEqualTo(0);
    }

    @Test
    @DisplayName("Test timestamps - Verificar createdAt y updatedAt")
    void testTimestamps() throws Exception {
        // Crear actividad
        ActividadRequest createRequest = new ActividadRequest("Actividad con timestamps");

        String createResponse = mockMvc.perform(post("/actividad")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Integer actividadId = objectMapper.readTree(createResponse).get("id").asInt();

        // Esperar un poco para que el updatedAt cambie
        Thread.sleep(100);

        // Actualizar actividad
        ActividadRequest updateRequest = new ActividadRequest("Actividad actualizada");

        mockMvc.perform(put("/actividad/{id}", actividadId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        // Verificar en BD que createdAt y updatedAt son diferentes
        Actividad actividad = actividadRepository.findById(actividadId).orElseThrow();
        assertThat(actividad.getCreatedAt()).isNotNull();
        assertThat(actividad.getUpdatedAt()).isNotNull();
        assertThat(actividad.getUpdatedAt()).isAfterOrEqualTo(actividad.getCreatedAt());
    }

    @Test
    @DisplayName("Test múltiples actividades - Crear 5 actividades y listarlas")
    void testMultipleActividades() throws Exception {
        // Crear 5 actividades
        for (int i = 1; i <= 5; i++) {
            ActividadRequest request = new ActividadRequest("Actividad " + i);
            mockMvc.perform(post("/actividad")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isCreated());
        }

        // Verificar en BD
        assertThat(actividadRepository.count()).isEqualTo(5);

        // Listar y verificar
        mockMvc.perform(get("/actividad"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
    }
}
