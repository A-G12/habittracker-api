package com.angel.habittracker;

import java.time.LocalDate;

public class FutureDateException extends RuntimeException {
    public FutureDateException(Long habitId, LocalDate date) {
        super("La fecha " + date + " esta adelantada a la actual");
    }
}
