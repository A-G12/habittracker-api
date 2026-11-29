package com.angel.habittracker;

import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDate;

@Service
public class HabitLogService {
    private HabitLogRepository logRepository;
    private HabitRepository habitRepository;

    public HabitLogService(HabitLogRepository logRepository, HabitRepository habitRepository) {
        this.logRepository = logRepository;
        this.habitRepository = habitRepository;
    }

    public HabitLogResponse logToday(Long habitId) {
        Habit habit = habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));
        LocalDate date = LocalDate.now();

        if(logRepository.existsByHabitIdAndDate(habitId, date)) {
            throw new DuplicateLogException(habitId,  date);
        }

        HabitLog saved = logRepository.save(new HabitLog(date, habit));
        return toResponse(saved);
    }

    public List<HabitLogResponse> findByHabit(Long habitId) {
        if(!habitRepository.existsById(habitId)) {
            throw new HabitNotFoundException(habitId);
        }
        return logRepository.findByHabitIdOrderByDateDesc(habitId).stream().map(log -> toResponse(log)).toList();
    }

    private HabitLogResponse toResponse(HabitLog habitLog) {
        return new HabitLogResponse(habitLog.getId(), habitLog.getDate(), habitLog.getHabit().getId());
    }
}
