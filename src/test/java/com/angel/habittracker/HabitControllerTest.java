package com.angel.habittracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HabitController.class)
public class HabitControllerTest {

    @Autowired      // Postman simulado por Spring
    private MockMvc mockMvc;

    @MockitoBean    // Mock registrado como bean
    private HabitService service;

    @Test
    void getById_cuandoExiste_responde200ConJson() throws Exception {
        // Arrange
        when(service.findById(1L)).thenReturn(new HabitResponse(1L, "Leer", "DAILY", null));

        // Act + Assert
        mockMvc.perform(get("/habits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Leer"));
    }

    @Test
    void getById_cuandoNoExiste_responde404() throws Exception {
        // Arrange
        when(service.findById(99L)).thenThrow(new HabitNotFoundException(99L));

        // Act + Assert
        mockMvc.perform(get("/habits/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void create_conDatosValidos_responde201() throws Exception {
        // Arrange
        when(service.create(any(HabitRequest.class))).thenReturn(new HabitResponse(5L, "Meditar", "DAILY", null));

        // Act + Assert
        mockMvc.perform(post("/habits")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "Meditar", "frequency": "DAILY"}
                        """))
        .andExpect(status().isCreated()).andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void create_conNombreVacio_responde400YNoLlamaAlService() throws Exception {
        mockMvc.perform(post("/habits")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"name": "", "frequency": "DAILY"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists());

        verify(service, never()).create(any());
    }

    @Test
    void delete_habitoValido_responde204() throws Exception {

        // Act + Assert
        mockMvc.perform(delete("/habits/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void delete_habitoInvalido_responde404() throws Exception {
        doThrow(new HabitNotFoundException(99L)).when(service).delete(99L);

        mockMvc.perform(delete("/habits/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Hábito no encontrado: 99"));
    }

    @Test
    void getAll_sinfiltro_respondeLista() throws Exception {
        // Arrange
        when(service.findAll(null)).thenReturn(List.of(
                new HabitResponse(1L, "Leer", "DAILY", null),
                new HabitResponse(2L, "Correr", "WEEKLY", null)
        ));

        mockMvc.perform(get("/habits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Leer"))
                .andExpect(jsonPath("$[1].frequency").value("WEEKLY"));
    }

}
