package com.csh.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object for schedule generation responses.
 * Contains generated schedules and any warnings or issues encountered during generation.
 */
public class GenerateResponseDTO {
    /** The list of generated schedules matching the user's criteria. */
    public List<ScheduleDTO> schedules = new ArrayList<>();

    /** The list of warnings or errors encountered (e.g., filtered sections, conflicts). */
    public List<String> issues = new ArrayList<>();
}
