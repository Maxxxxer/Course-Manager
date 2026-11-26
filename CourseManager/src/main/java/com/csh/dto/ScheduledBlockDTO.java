package com.csh.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Data Transfer Object for ScheduledBlock information.
 * Represents a single time block in a schedule for client-server communication.
 */
public class ScheduledBlockDTO {
    /** The day of the week this block occurs. */
    public DayOfWeek day;

    /** The start time of the block. */
    public LocalTime start;

    /** The end time of the block. */
    public LocalTime end;

    /** The course code for this block. */
    public String courseCode;

    /** The section identifier for this block. */
    public String sectionId;
}
