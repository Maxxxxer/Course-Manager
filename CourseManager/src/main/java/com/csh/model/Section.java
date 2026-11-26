package com.csh.model;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a specific section of a course with meeting times and enrollment status.
 *
 * <p>Abstraction Function:
 * AF(s) = a section identified by s.id, meeting on days s.days from s.start to s.end,
 *         with enrollment status s.isFull
 *
 * <p>Representation Invariant:
 * - id is non-null and unique
 * - days is non-null (may be empty)
 * - if start and end are non-null, start must be before end
 * - isFull indicates whether the section has reached capacity
 */
public class Section {
    private String id;
    private Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
    private LocalTime start;
    private LocalTime end;
    private boolean isFull;

    /**
     * Constructs a Section with a randomly generated UUID as the id.
     */
    public Section() {
        this.id = UUID.randomUUID().toString();
    }

    /**
     * Constructs a Section with the specified attributes.
     *
     * @param id the section identifier (generates UUID if null)
     * @param days the set of days this section meets (uses empty set if null)
     * @param start the start time of the section
     * @param end the end time of the section
     * @param isFull true if the section is at capacity, false otherwise
     */
    public Section(String id, Set<DayOfWeek> days, LocalTime start, LocalTime end, boolean isFull) {
        this.id = id == null ? UUID.randomUUID().toString() : id;
        this.days = days == null ? EnumSet.noneOf(DayOfWeek.class) : EnumSet.copyOf(days);
        this.start = start;
        this.end = end;
        this.isFull = isFull;
    }

    /**
     * Returns the section identifier.
     *
     * @return the section id
     */
    public String getId() { return id; }

    /**
     * Returns the set of days this section meets.
     *
     * @return the set of meeting days (never null)
     */
    public Set<DayOfWeek> getDays() { return days == null ? EnumSet.noneOf(DayOfWeek.class) : days; }

    /**
     * Returns the start time of the section.
     *
     * @return the start time
     */
    public LocalTime getStart() { return start; }

    /**
     * Returns the end time of the section.
     *
     * @return the end time
     */
    public LocalTime getEnd() { return end; }

    /**
     * Returns whether this section is at full capacity.
     *
     * @return true if the section is full, false otherwise
     */
    public boolean isFull() { return isFull; }

    /**
     * Sets the section identifier.
     *
     * @param id the section id to set (generates UUID if null)
     */
    public void setId(String id) {
        this.id = id == null ? UUID.randomUUID().toString() : id;
    }

    /**
     * Sets the days this section meets.
     *
     * @param days the set of days to set (uses empty set if null)
     */
    public void setDays(Set<DayOfWeek> days) {
        this.days = days == null ? EnumSet.noneOf(DayOfWeek.class) : EnumSet.copyOf(days);
    }

    /**
     * Sets the start time of the section.
     *
     * @param start the start time to set
     */
    public void setStart(LocalTime start) {
        this.start = start;
    }

    /**
     * Sets the end time of the section.
     *
     * @param end the end time to set
     */
    public void setEnd(LocalTime end) {
        this.end = end;
    }

    /**
     * Sets whether this section is at full capacity.
     *
     * @param full true if the section is full, false otherwise
     */
    public void setFull(boolean full) {
        isFull = full;
    }
}
