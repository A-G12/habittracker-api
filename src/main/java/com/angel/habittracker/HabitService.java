package com.angel.habittracker;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class HabitService {
    private final HabitRepository repository;
    private final HabitLogRepository logRepository;

    public HabitService(HabitRepository repository, HabitLogRepository logRepository) {
        this.repository = repository;
        this.logRepository = logRepository;
    }

    public List<HabitResponse> findAll(String name) {
        List<Habit> habits = (name == null)
                ? repository.findAll()
                : repository.findByNameContainingIgnoreCase(name);
        return habits.stream().map(h -> toResponse(h)).toList();
    }

    private HabitResponse toResponse(Habit habit){
        return new HabitResponse(habit.getId(), habit.getName(), habit.getFrequency(), habit.getDescription());
    }

    public HabitResponse findById(Long id) {
        Habit habit = repository.findById(id)
                .orElseThrow(() -> new HabitNotFoundException(id));
        return toResponse(habit);
    }

    public List<HabitResponse> findByFrequency(String frequency) {
        List<Habit> habits = repository.findByFrequency(frequency);
        return habits.stream().map(h -> toResponse(h)).toList();
    }

    public HabitResponse create(HabitRequest request) {
        Habit habit = new Habit(null, request.name(),  request.frequency());
        habit.setDescription(request.description());
        Habit saved = repository.save(habit);
        return toResponse(saved);
    }

    public Long count() {
        return repository.count();
    }

    public HabitResponse update(Long id, HabitRequest request){
        if(!repository.existsById(id)){
            throw new HabitNotFoundException(id);
        }
        Habit habit = new Habit(id, request.name(), request.frequency());
        habit.setDescription(request.description());
        Habit saved = repository.save(habit);
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id){
        if(!repository.existsById(id)){
            throw new HabitNotFoundException(id);
        }
        logRepository.deleteByHabitId(id);
        repository.deleteById(id);
    }

}
