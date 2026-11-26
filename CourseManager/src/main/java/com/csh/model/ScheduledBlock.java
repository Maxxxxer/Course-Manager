package com.csh.model;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Represents a single time block in a schedule for a specific course section.
 * This is an immutable value object representing one occurrence of a class meeting.
 *
 * <p>Abstraction Function:
 * AF(b) = a class meeting on day b.day from b.start to b.end for course b.courseCode,
 *         section b.sectionId
 *
 * <p>Representation Invariant:
 * - if start and end are non-null, start must be before end
 * - courseCode and sectionId reference the course and section this block belongs to
 */
public class ScheduledBlock {
    private DayOfWeek day;
    private LocalTime start;
    private LocalTime end;
    private String courseCode;
    private String sectionId;

    /**
     * Constructs a default ScheduledBlock with null fields.
     */
    public ScheduledBlock() {}

    /**
     * Constructs a ScheduledBlock with the specified attributes.
     *
     * @param day the day of the week this block occurs
     * @param start the start time of the block
     * @param end the end time of the block
     * @param courseCode the course code for this block
     * @param sectionId the section identifier for this block
     */
    public ScheduledBlock(DayOfWeek day, LocalTime start, LocalTime end, String courseCode, String sectionId) {
        this.day = day;
        this.start = start;
        this.end = end;
        this.courseCode = courseCode;
        this.sectionId = sectionId;
    }

    /**
     * Returns the day of the week for this block.
     *
     * @return the day of the week
     */
    public DayOfWeek getDay() { return day; }

    /**
     * Returns the start time of this block.
     *
     * @return the start time
     */
    public LocalTime getStart() { return start; }

    /**
     * Returns the end time of this block.
     *
     * @return the end time
     */
    public LocalTime getEnd() { return end; }

    /**
     * Returns the course code for this block.
     *
     * @return the course code
     */
    public String getCourseCode() { return courseCode; }

    /**
     * Returns the section identifier for this block.
     *
     * @return the section id
     */
    public String getSectionId() { return sectionId; }
}
