package com.csh.dto;

import java.util.List;

/**
 * Data Transfer Object for Schedule information.
 * Contains schedule blocks and course summary for client-server communication.
 */
public class ScheduleDTO {
    /** The schedule identifier. */
    public String id;

    /** The list of scheduled time blocks. */
    public List<ScheduledBlockDTO> blocks;

    /** The list of course codes in this schedule. */
    public List<String> courseCodes;
}
