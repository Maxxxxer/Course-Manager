package com.csh.repository;

import com.csh.dto.ScheduleDTO;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory implementation of SavedScheduleRepository.
 * Stores schedules in a concurrent hash map, suitable for testing or temporary storage.
 *
 * <p>Thread-safety: This implementation is thread-safe using ConcurrentHashMap.
 */
public class InMemorySavedScheduleRepository implements SavedScheduleRepository {
    private final Map<String, ScheduleDTO> store = new ConcurrentHashMap<>();

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ScheduleDTO> findAll() {
        return new ArrayList<>(store.values());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<ScheduleDTO> findById(String id) {
        if (id == null) return Optional.empty();
        return Optional.ofNullable(store.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<ScheduleDTO> save(ScheduleDTO dto) {
        if (dto == null || dto.id == null) return Optional.empty();
        store.put(dto.id, dto);
        return Optional.of(dto);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean deleteById(String id) {
        return store.remove(id) != null;
    }
}
