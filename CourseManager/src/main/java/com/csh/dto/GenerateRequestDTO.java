package com.csh.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Data Transfer Object for schedule generation requests.
 * Contains user course selections and scheduling preferences.
 */
public class GenerateRequestDTO {
    /** The list of courses selected by the user with section constraints. */
    public List<SelectedCourseDTO> selections;

    /** The user's scheduling preferences and constraints. Serialized as "constraints" in JSON. */
    @SerializedName("constraints")
    public UserPreferencesDTO preferences;
}
