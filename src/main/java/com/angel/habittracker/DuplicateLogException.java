package com.angel.habittracker;

import java.time.LocalDate;

public class DuplicateLogException extends RuntimeException {
    public DuplicateLogException(Long habitId, LocalDate date) {
        super("El habito " + habitId + " ya existe en el sistema para la fecha " + date);
    }
}
