package com.csh.model;

import java.util.List;
import java.util.Objects;

/**
 * Represents a university course offering with multiple sections.
 *
 * <p>Abstraction Function:
 * AF(c) = a course with code c.code, name c.name, taught by c.instructor,
 *         offering sections c.sections
 *
 * <p>Representation Invariant:
 * - code is unique and identifies the course
 * - sections may be empty but not null
 * - two courses are equal if and only if they have the same code
 */
public class Course {
    private String code;       // e.g., CPEN221
    private String name;       // Software Development
    private String instructor;
    private List<Section> sections;

    /**
     * Constructs a default Course with null fields.
     */
    public Course() {}

    /**
     * Constructs a Course with the specified attributes.
     *
     * @param code the course code (e.g., "CPEN221")
     * @param name the course name (e.g., "Software Development")
     * @param instructor the instructor name
     * @param sections the list of sections offered for this course
     */
    public Course(String code, String name, String instructor, List<Section> sections) {
        this.code = code;
        this.name = name;
        this.instructor = instructor;
        this.sections = sections;
    }

    /**
     * Returns the course code.
     *
     * @return the course code (e.g., "CPEN221")
     */
    public String getCode() { return code; }

    /**
     * Returns the course name.
     *
     * @return the course name
     */
    public String getName() { return name; }

    /**
     * Returns the instructor name.
     *
     * @return the instructor name
     */
    public String getInstructor() { return instructor; }

    /**
     * Returns the list of sections for this course.
     *
     * @return the list of sections
     */
    public List<Section> getSections() { return sections; }

    /**
     * Sets the course code.
     *
     * @param code the course code to set
     */
    public void setCode(String code) { this.code = code; }

    /**
     * Sets the course name.
     *
     * @param name the course name to set
     */
    public void setName(String name) { this.name = name; }

    /**
     * Sets the instructor name.
     *
     * @param instructor the instructor name to set
     */
    public void setInstructor(String instructor) { this.instructor = instructor; }

    /**
     * Sets the sections for this course.
     *
     * @param sections the list of sections to set
     */
    public void setSections(List<Section> sections) { this.sections = sections; }

    /**
     * Compares this course with another object for equality.
     * Two courses are equal if they have the same course code.
     *
     * @param o the object to compare with
     * @return true if the courses have the same code, false otherwise
     */
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course course = (Course) o;
        return Objects.equals(code, course.code);
    }
    /**
     * Returns a hash code value for this course based on its code.
     *
     * @return a hash code value for this course
     */
    @Override public int hashCode() { return Objects.hash(code); }
}
