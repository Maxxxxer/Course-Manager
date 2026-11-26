package com.csh.repository;

import com.csh.dto.ScheduleDTO;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for persisting and retrieving saved schedules.
 * Supports CRUD operations on schedule data.
 */
public interface SavedScheduleRepository {
    /**
     * Retrieves all saved schedules.
     *
     * @return the list of all schedules, or an empty list if none exist
     */
    List<ScheduleDTO> findAll();

    /**
     * Finds a schedule by its identifier.
     *
     * @param id the schedule identifier
     * @return an Optional containing the schedule if found, or empty if not found
     */
    Optional<ScheduleDTO> findById(String id);

    /**
     * Saves or updates a schedule.
     *
     * @param dto the schedule to save
     * @return an Optional containing the saved schedule if successful, or empty if failed
     */
    Optional<ScheduleDTO> save(ScheduleDTO dto);

    /**
     * Deletes a schedule by its identifier.
     *
     * @param id the schedule identifier
     * @return true if the schedule was deleted, false if not found
     */
    boolean deleteById(String id);
}
