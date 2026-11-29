package com.angel.habittracker;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HabitRepository extends JpaRepository<Habit, Long> {

    List<Habit> findByNameContainingIgnoreCase(String name);

    List<Habit> findByFrequency(String frequency);
}
