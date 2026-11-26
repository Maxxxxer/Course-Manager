package com.csh.service;

import com.csh.dto.ScheduleDTO;
import com.csh.repository.SavedScheduleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Service layer for saved schedule operations.
 * Provides business logic for persisting and retrieving user schedules,
 * including automatic ID generation.
 */
public class SavedScheduleService {
    private final SavedScheduleRepository repo;

    /**
     * Constructs a SavedScheduleService with the specified repository.
     *
     * @param repo the schedule repository to use for data access
     */
    public SavedScheduleService(SavedScheduleRepository repo) {
        this.repo = repo;
    }

    /**
     * Retrieves all saved schedules.
     *
     * @return the list of all schedules
     */
    public List<ScheduleDTO> getAll() {
        return new ArrayList<>(repo.findAll());
    }

    /**
     * Finds a schedule by its identifier.
     *
     * @param id the schedule identifier
     * @return an Optional containing the schedule if found, or empty if not found
     */
    public Optional<ScheduleDTO> findById(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        return repo.findById(id);
    }

    /**
     * Saves a schedule, generating a sequential ID if needed.
     * If the schedule has no ID or an invalid ID format, generates a new
     * sequential ID in the format "SCH-NNN".
     *
     * @param dto the schedule to save
     * @return an Optional containing the saved schedule if successful, or empty if failed
     */
    public Optional<ScheduleDTO> save(ScheduleDTO dto) {
        if (dto == null) return Optional.empty();
        if (dto.id == null || dto.id.isBlank() || !dto.id.matches("SCH-\\d+")) {
            dto.id = nextSequentialId();
        }
        return repo.save(dto);
    }

    /**
     * Deletes a schedule by its identifier.
     *
     * @param id the schedule identifier
     * @return true if the schedule was deleted, false if not found
     */
    public boolean deleteById(String id) {
        if (id == null || id.isBlank()) return false;
        return repo.deleteById(id);
    }

    /**
     * Generates the next sequential schedule ID in the format "SCH-NNN".
     *
     * @return the next sequential ID
     */
    private String nextSequentialId() {
        int max = repo.findAll().stream()
                .map(s -> s.id)
                .filter(Objects::nonNull)
                .filter(id -> id.startsWith("SCH-"))
                .map(id -> id.substring(4))
                .filter(num -> num.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
        int next = max + 1;
        return String.format("SCH-%03d", next);
    }
}
