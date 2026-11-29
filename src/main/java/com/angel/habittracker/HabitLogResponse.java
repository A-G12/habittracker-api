package com.angel.habittracker;

import java.time.LocalDate;

public record HabitLogResponse(Long id, LocalDate date, Long habitId) {
}