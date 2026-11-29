package com.angel.habittracker;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/habits/{habitId}/logs")
public class HabitLogController {
    private final HabitLogService service;

    public HabitLogController(HabitLogService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<HabitLogResponse> logToday(@PathVariable Long habitId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.logToday(habitId));
    }

    @GetMapping
    public List<HabitLogResponse> getLogs(@PathVariable Long habitId) {
        return service.findByHabit(habitId);
    }
}
