package com.angel.habittracker;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface HabitLogRepository extends JpaRepository<HabitLog, Long> {
    List<HabitLog> findByHabitIdOrderByDateDesc(Long habitId);
    List<HabitLog> findByHabitIdOrderByDateAsc(Long habitId);
    boolean existsByHabitIdAndDate(Long habitId, LocalDate date);
    void deleteByHabitId(Long habitId);
}
