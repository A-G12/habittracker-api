package com.angel.habittracker;

import org.springframework.format.annotation.DateTimeFormat;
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
    public ResponseEntity<HabitLogResponse> log(@PathVariable Long habitId, @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.log(habitId, date));
    }

    @GetMapping
    public List<HabitLogResponse> getLogs(@PathVariable Long habitId) {
        return service.findByHabit(habitId);
    }

    @GetMapping("/streak")
    public StreakResponse getStreak(@PathVariable Long habitId) {
        return service.getStreak(habitId);
    }
}
