package com.csh.dto;

import java.util.List;

/**
 * Data Transfer Object for a user-selected course with constraints.
 * Contains the course code and sections that are unavailable to the user.
 */
public class SelectedCourseDTO {
    /** The course code selected by the user. */
    public String courseCode;

    /** The list of section IDs that are unavailable or excluded by the user. */
    public List<String> unavailableSectionIds;
}
