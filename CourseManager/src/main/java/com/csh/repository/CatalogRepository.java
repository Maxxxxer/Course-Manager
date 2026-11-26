package com.csh.repository;

import com.csh.model.Course;

import java.util.List;

/**
 * Repository interface for accessing course catalog data.
 * Provides methods to retrieve course information for the current semester.
 */
public interface CatalogRepository {
    /**
     * Loads all courses available in the current semester.
     *
     * @return the list of courses, or an empty list if none available
     */
    List<Course> loadCurrentSemester();
}
