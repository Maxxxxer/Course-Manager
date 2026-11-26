package com.csh.model;

import java.util.List;
import java.util.UUID;

/**
 * Represents a generated course schedule containing time blocks and course information.
 *
 * <p>Abstraction Function:
 * AF(s) = a schedule identified by s.id, containing time blocks s.blocks for courses s.courseCodes
 *
 * <p>Representation Invariant:
 * - id is non-null and unique
 * - blocks contains the flattened schedule events for displaying on a grid
 * - courseCodes contains a summary list of all courses in this schedule
 */
public class Schedule {
    private String id;
    private List<ScheduledBlock> blocks;  // flattened events for grid
    private List<String> courseCodes;     // summary list

    /**
     * Constructs a Schedule with a randomly generated UUID as the id.
     */
    public Schedule() {
        this.id = UUID.randomUUID().toString();
    }

    /**
     * Constructs a Schedule with the specified attributes.
     *
     * @param id the schedule identifier (generates UUID if null)
     * @param blocks the list of scheduled time blocks
     * @param courseCodes the list of course codes in this schedule
     */
    public Schedule(String id, List<ScheduledBlock> blocks, List<String> courseCodes) {
        this.id = id == null ? UUID.randomUUID().toString() : id;
        this.blocks = blocks;
        this.courseCodes = courseCodes;
    }

    /**
     * Returns the schedule identifier.
     *
     * @return the schedule id
     */
    public String getId() { return id; }

    /**
     * Returns the list of scheduled time blocks.
     *
     * @return the list of blocks
     */
    public List<ScheduledBlock> getBlocks() { return blocks; }

    /**
     * Returns the list of course codes in this schedule.
     *
     * @return the list of course codes
     */
    public List<String> getCourseCodes() { return courseCodes; }

    /**
     * Sets the schedule identifier.
     *
     * @param id the schedule id to set
     */
    public void setId(String id) { this.id = id; }

    /**
     * Sets the list of scheduled time blocks.
     *
     * @param blocks the list of blocks to set
     */
    public void setBlocks(List<ScheduledBlock> blocks) { this.blocks = blocks; }

    /**
     * Sets the list of course codes.
     *
     * @param courseCodes the list of course codes to set
     */
    public void setCourseCodes(List<String> courseCodes) { this.courseCodes = courseCodes; }
}
