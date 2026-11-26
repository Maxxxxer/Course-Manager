package com.csh.repository;

import com.csh.model.Course;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory implementation of CatalogRepository.
 * Stores course data in memory, suitable for testing or temporary storage.
 *
 * <p>Thread-safety: This implementation is thread-safe for reads but assumes
 * the course list is initialized once and not modified afterward.
 */
public class InMemoryCatalogRepository implements CatalogRepository {
    private final List<Course> courses;

    /**
     * Constructs an InMemoryCatalogRepository with the specified courses.
     *
     * @param courses the list of courses to store (copied defensively)
     */
    public InMemoryCatalogRepository(List<Course> courses) {
        this.courses = courses == null ? new ArrayList<>() : new ArrayList<>(courses);
    }

    /**
     * {@inheritDoc}
     *
     * @return an unmodifiable list of courses
     */
    @Override
    public List<Course> loadCurrentSemester() {
        return Collections.unmodifiableList(courses);
    }
}
