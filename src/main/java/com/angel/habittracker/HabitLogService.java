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

    public HabitLogResponse log(Long habitId, LocalDate date) {
        LocalDate day = (date == null) ? LocalDate.now() : date;
        if(day.isAfter(LocalDate.now())) { throw new FutureDateException(habitId, date);}
        Habit habit = habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));

        if(logRepository.existsByHabitIdAndDate(habitId, date)) {
            throw new DuplicateLogException(habitId, day);
        }

        HabitLog saved = logRepository.save(new HabitLog(date, habit));
        return toResponse(saved);
    }

    public StreakResponse getStreak(Long habitId) {
        if (!habitRepository.existsById(habitId)) {
            throw new HabitNotFoundException(habitId);
        }

        List<LocalDate> dates = logRepository.findByHabitIdOrderByDateDesc(habitId)
                .stream().map(log -> log.getDate()).toList();

        LocalDate expected = LocalDate.now();
        if (!dates.isEmpty() && !dates.get(0).equals(expected)) {
            expected = expected.minusDays(1);                      // hoy aún no lo marca, asi que se cuenta desde ayer
        }

        int streak = 0;
        for (LocalDate date : dates) {
            if (date.equals(expected)) {
                streak++;
                expected = expected.minusDays(1);
            } else {
                break;
            }
        }
        int bestStreak = calculateBestStreak(dates);
        return new StreakResponse(habitId, streak, bestStreak);
    }

    private int calculateBestStreak(List<LocalDate> dates) {
        if (dates.isEmpty()) {
            return 0;
        }

        int bestStreak = 1;
        int currentStreak = 1;
        for (int i = 1; i < dates.size(); i++) {
            LocalDate previous = dates.get(i - 1);
            LocalDate current = dates.get(i);
            if (current.equals(previous.minusDays(1))) {
                currentStreak++;
            } else{
                currentStreak = 1;
            }
            if (currentStreak > bestStreak) {
                bestStreak = currentStreak;
            }
        }
        return bestStreak;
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
