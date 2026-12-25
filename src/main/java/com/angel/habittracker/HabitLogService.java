package com.angel.habittracker;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.ILoggerFactory;

@Service
public class HabitLogService {
    private HabitLogRepository logRepository;
    private HabitRepository habitRepository;
    private static final Logger logger = LoggerFactory.getLogger(HabitLogService.class);

    public HabitLogService(HabitLogRepository logRepository, HabitRepository habitRepository) {
        this.logRepository = logRepository;
        this.habitRepository = habitRepository;
    }

    public HabitLogResponse log(Long habitId, LocalDate date) {
        LocalDate day = (date == null) ? LocalDate.now() : date;
        if(day.isAfter(LocalDate.now())) { throw new FutureDateException(habitId, day);}
        Habit habit = habitRepository.findById(habitId).orElseThrow(() -> new HabitNotFoundException(habitId));

        if(logRepository.existsByHabitIdAndDate(habitId, day)) {
            logger.warn("Registro duplicado rechazado: hábito {} en fecha {}", habitId, day);
            throw new DuplicateLogException(habitId, day);
        }

        HabitLog saved = logRepository.save(new HabitLog(day, habit));
        logger.info("Registro creado: id {} para hábito {} con fecha {}", saved.getId(), habitId, day);
        return toResponse(saved);
    }

    public StreakResponse getStreak(Long habitId) {
        if (!habitRepository.existsById(habitId)) {
            throw new HabitNotFoundException(habitId);
        }

        List<LocalDate> dates = logRepository.findByHabitIdOrderByDateDesc(habitId)
                .stream().map(log -> log.getDate()).toList();

        logger.debug("Calculando racha del hábito {}: {} registros", habitId, dates.size());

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
