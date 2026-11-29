package com.angel.habittracker;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "habit_logs",
        uniqueConstraints = @UniqueConstraint(columnNames = {"habit_id", "date"}))

public class HabitLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "habit_id")
    private Habit habit;

    public HabitLog() { }

    public HabitLog(LocalDate date, Habit habit) {
        this.date = date;
        this.habit = habit;
    }

    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public Habit getHabit() { return habit; }
}
