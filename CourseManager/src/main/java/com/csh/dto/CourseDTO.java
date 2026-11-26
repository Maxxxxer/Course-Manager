package com.csh.dto;

import java.util.List;

/**
 * Data Transfer Object for Course information.
 * Contains course details and associated sections for client-server communication.
 */
public class CourseDTO {
    /** The course code (e.g., "CPEN221"). */
    public String code;

    /** The course name (e.g., "Software Development"). */
    public String name;

    /** The instructor name. */
    public String instructor;

    /** The list of sections offered for this course. */
    public List<SectionDTO> sections;
}
