package com.angel.habittracker;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class HabitService {
    private final HabitRepository repository;
    private final HabitLogRepository logRepository;
    private static final Logger logger = LoggerFactory.getLogger(HabitService.class);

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
                .orElseThrow(() -> {
                    logger.warn("Hábito con id {} no encontrado", id);
                    return new HabitNotFoundException(id);
                });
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
        logger.info("Hábito creado: id {}, frecuencia {}, descripción: '{}' para hábito {}", saved.getId(), saved.getFrequency(), saved.getDescription(), saved.getName());
        return toResponse(saved);
    }

    public Long count() {
        return repository.count();
    }

    public HabitResponse update(Long id, HabitRequest request){
        if(!repository.existsById(id)){
            logger.warn("Hábito con id {} no encontrado", id);
            throw new HabitNotFoundException(id);
        }
        Habit habit = new Habit(id, request.name(), request.frequency());
        habit.setDescription(request.description());
        Habit saved = repository.save(habit);
        logger.info("Hábito actualizado: id {}, frecuencia {}, descripción: '{}' para hábito {}", saved.getId(), saved.getFrequency(), saved.getDescription(), saved.getName());
        return toResponse(saved);
    }

    @Transactional
    public void delete(Long id){
        if(!repository.existsById(id)){
            logger.warn("Hábito con id {} no encontrado", id);
            throw new HabitNotFoundException(id);
        }
        logRepository.deleteByHabitId(id);
        logger.info("Hábito eliminado: hábito con id {}", id);
        repository.deleteById(id);
    }

}
