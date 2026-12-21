package com.angel.habittracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HabitServiceTest {

    @Mock
    private HabitRepository habitRepository;

    @Mock
    private HabitLogRepository logRepository;

    @InjectMocks
    private HabitService service;

    @Test
    void findById_cuandoExiste_regresaElHabito() {
        Habit habit = new Habit(1L, "Leer", "DAILY");
        when(habitRepository.findById(1L)).thenReturn(Optional.of(habit));

        // Act
        HabitResponse result = service.findById(1L);

        // Assert
        assertEquals(1L, result.id());
        assertEquals("Leer", result.name());
        assertEquals("DAILY", result.frequency());
    }

    @Test
    void findById_cuandoNoExiste_lanzaHabitNotFound() {
        // Arrange: el mock responde "vacío"
        when(habitRepository.findById(99L)).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(HabitNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void delete_cuandoExiste_borraRegistrosYHabito() {
        // Arrange
        when(habitRepository.existsById(1L)).thenReturn(true);

        // Act
        service.delete(1L);

        // Assert
        verify(logRepository).deleteByHabitId(1L);
        verify(habitRepository).deleteById(1L);
    }

    @Test
    void delete_cuandoNoExiste_compruebaExistencia() {
        // Arrange
        when(habitRepository.existsById(99L)).thenReturn(false);

        // Act + Assert
        assertThrows(HabitNotFoundException.class, () -> service.delete(99L));
        verify(logRepository, never()).deleteByHabitId(any());
        verify(habitRepository, never()).deleteById(any());
    }

    @Test
    void create_asignacionDefinida() {
        // Arrange
        HabitRequest request = new HabitRequest("Meditar", "DAILY", null);
        when(habitRepository.save(any(Habit.class))).thenReturn(new Habit(5L, "Meditar", "DAILY"));

        // Act
        HabitResponse result = service.create(request);

        // Assert
        assertEquals(5L, result.id());
        assertEquals("Meditar", result.name());
    }

}