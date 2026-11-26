package com.csh.model;

import java.time.Duration;
import java.time.LocalTime;

/**
 * Represents user preferences and constraints for schedule generation.
 *
 * <p>Abstraction Function:
 * AF(p) = schedule preferences with earliest start time p.earliestStart,
 *         maximum daily duration p.maxDailyDuration, avoiding consecutive classes
 *         if p.avoidConsecutive, and avoiding long breaks if p.avoidLongBreaks
 *
 * <p>Representation Invariant:
 * - earliestStart, if non-null, specifies the earliest acceptable class start time
 * - maxDailyDuration, if non-null, specifies the maximum total class time per day
 * - avoidConsecutive indicates preference for gaps between classes
 * - avoidLongBreaks indicates preference against excessive idle time
 */
public class UserPreferences {
    private LocalTime earliestStart;          // e.g., 09:00 (no 8am)
    private Duration maxDailyDuration;        // e.g., PT6H
    private boolean avoidConsecutive;         // true -> prefer gaps
    private boolean avoidLongBreaks;          // true -> avoid long idle blocks

    /**
     * Constructs default UserPreferences with no constraints.
     */
    public UserPreferences() {
    }

    /**
     * Constructs UserPreferences with the specified constraints.
     *
     * @param earliestStart the earliest acceptable start time (null for no constraint)
     * @param maxDailyDuration the maximum daily class duration (null for no constraint)
     * @param avoidConsecutive true to prefer gaps between classes
     * @param avoidLongBreaks true to avoid long idle periods
     */
    public UserPreferences(LocalTime earliestStart, Duration maxDailyDuration, boolean avoidConsecutive, boolean avoidLongBreaks) {
        this.earliestStart = earliestStart;
        this.maxDailyDuration = maxDailyDuration;
        this.avoidConsecutive = avoidConsecutive;
        this.avoidLongBreaks = avoidLongBreaks;
    }

    /**
     * Returns the earliest acceptable class start time.
     *
     * @return the earliest start time, or null if no constraint
     */
    public LocalTime getEarliestStart() { return earliestStart; }

    /**
     * Returns the maximum daily class duration.
     *
     * @return the maximum daily duration, or null if no constraint
     */
    public Duration getMaxDailyDuration() { return maxDailyDuration; }

    /**
     * Returns whether to avoid consecutive classes.
     *
     * @return true if gaps between classes are preferred
     */
    public boolean isAvoidConsecutive() { return avoidConsecutive; }

    /**
     * Returns whether to avoid long breaks.
     *
     * @return true if long idle periods should be avoided
     */
    public boolean isAvoidLongBreaks() { return avoidLongBreaks; }

    /**
     * Sets the earliest acceptable class start time.
     *
     * @param earliestStart the earliest start time to set
     */
    public void setEarliestStart(LocalTime earliestStart) {
        this.earliestStart = earliestStart;
    }

    /**
     * Sets the maximum daily class duration.
     *
     * @param maxDailyDuration the maximum daily duration to set
     */
    public void setMaxDailyDuration(Duration maxDailyDuration) {
        this.maxDailyDuration = maxDailyDuration;
    }

    /**
     * Sets whether to avoid consecutive classes.
     *
     * @param avoidConsecutive true to prefer gaps between classes
     */
    public void setAvoidConsecutive(boolean avoidConsecutive) {
        this.avoidConsecutive = avoidConsecutive;
    }

    /**
     * Sets whether to avoid long breaks.
     *
     * @param avoidLongBreaks true to avoid long idle periods
     */
    public void setAvoidLongBreaks(boolean avoidLongBreaks) {
        this.avoidLongBreaks = avoidLongBreaks;
    }
}
