package com.csh.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Set;

/**
 * Data Transfer Object for Section information.
 * Contains section meeting times and enrollment status for client-server communication.
 */
public class SectionDTO {
    /** The section identifier. */
    public String id;

    /** The set of days this section meets. */
    public Set<DayOfWeek> days;

    /** The start time of the section. */
    public LocalTime start;

    /** The end time of the section. */
    public LocalTime end;

    /** True if the section is at full capacity, false otherwise. */
    public boolean isFull;
}
