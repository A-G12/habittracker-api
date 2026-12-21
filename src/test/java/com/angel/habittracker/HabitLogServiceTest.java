package com.angel.habittracker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class HabitLogServiceTest {

    @Mock
    private HabitLogRepository logRepository;

    @Mock
    private HabitRepository habitRepository;

    @InjectMocks
    private HabitLogService service;

    @Test
    void log_cuandoExisteRegistro_lanzaDuplicado(){
        // Arrange
        when(habitRepository.findById(1L)).thenReturn(Optional.of(new Habit(1L, "Correr", "WEEKLY")));
        when(logRepository.existsByHabitIdAndDate(1L, LocalDate.now())).thenReturn(true);

        // Act + Assert
        assertThrows(DuplicateLogException.class, () -> service.log(1L, null));
        verify(logRepository, never()).save(any());
    }

    @Test
    void getStreak_conHueco_cuentaRachaSeguida() {
        // Arrange
        Habit habit = new Habit(5L, "Meditar", "DAILY");
        LocalDate today = LocalDate.now();
        when(habitRepository.existsById(1L)).thenReturn(true);
        when(logRepository.findByHabitIdOrderByDateDesc(1L)).thenReturn(List.of(new HabitLog(today, habit), new HabitLog(today.minusDays(1), habit), new HabitLog(today.minusDays(2), habit), new HabitLog(today.minusDays(4), habit)));

        // Act
        StreakResponse response =service.getStreak(1L);

        // Assert
        assertEquals(3, response.currentStreak());
        assertEquals(3, response.bestStreak());
    }
}
