package com.csh.dto;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Data Transfer Object for UserPreferences.
 * Contains user constraints for schedule generation in client-server communication.
 */
public class UserPreferencesDTO {
    /** The earliest acceptable class start time (null for no constraint). */
    public LocalTime earliestStart;

    /** The maximum daily class duration (null for no constraint). */
    public Duration maxDailyDuration;

    /** True to prefer gaps between classes, false otherwise. */
    public boolean avoidConsecutive;

    /** True to avoid long idle periods, false otherwise. */
    public boolean avoidLongBreaks;
}
