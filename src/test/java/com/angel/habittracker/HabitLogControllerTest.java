package com.angel.habittracker;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HabitLogController.class)
public class HabitLogControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private HabitLogService service;

    @Test
    void log_cuandoHayDuplicado_responde409() throws Exception {
        when(service.log(eq(1L), any())).thenThrow(new DuplicateLogException(1L, LocalDate.now()));

        mockMvc.perform(post("/habits/1/logs"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }
}

