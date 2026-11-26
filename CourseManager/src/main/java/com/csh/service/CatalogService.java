package com.csh.service;

import com.csh.dto.CourseDTO;
import com.csh.model.Course;
import com.csh.repository.CatalogRepository;
import com.csh.util.DtoMapper;

import java.util.List;
import java.util.Optional;

/**
 * Service layer for course catalog operations.
 * Provides business logic for retrieving course information.
 */
public class CatalogService {

    private final CatalogRepository repo;

    /**
     * Constructs a CatalogService with the specified repository.
     *
     * @param repo the catalog repository to use for data access
     */
    public CatalogService(CatalogRepository repo) {
        this.repo = repo;
    }

    /**
     * Retrieves all courses for the current semester as DTOs.
     *
     * @return the list of course DTOs
     */
    public List<CourseDTO> getCurrentSemesterCourses() {
        return DtoMapper.toDtoCourses(repo.loadCurrentSemester());
    }

    /**
     * Finds a course by its code (case-insensitive).
     *
     * @param courseCode the course code to search for
     * @return an Optional containing the course if found, or empty if not found
     */
    public Optional<Course> findCourse(String courseCode) {
        if (courseCode == null) return Optional.empty();
        return repo.loadCurrentSemester().stream()
                .filter(c -> courseCode.equalsIgnoreCase(c.getCode()))
                .findFirst();
    }

    /**
     * Retrieves all courses for the current semester as model objects.
     *
     * @return the list of courses
     */
    public List<Course> getCourses() {
        return repo.loadCurrentSemester();
    }
}
