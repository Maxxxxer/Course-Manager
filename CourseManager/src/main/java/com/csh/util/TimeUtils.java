package com.csh.util;

import com.csh.model.Section;

import java.time.DayOfWeek;
import java.util.Collection;

/**
 * Utility class for time-related operations on course sections.
 * Provides methods for checking time conflicts and validating time constraints.
 */
public class TimeUtils {
    private TimeUtils() {}

    /**
     * Checks if two sections overlap in time.
     * Sections overlap if they meet on the same day and their time ranges intersect.
     *
     * @param a the first section
     * @param b the second section
     * @return true if the sections overlap, false otherwise
     */
    public static boolean overlaps(Section a, Section b) {
        if (a == null || b == null) return false;
        for (DayOfWeek day : a.getDays()) {
            if (b.getDays().contains(day)) {
                if (a.getStart().isBefore(b.getEnd()) && b.getStart().isBefore(a.getEnd())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks if any two sections in a collection overlap.
     *
     * @param sections the collection of sections to check
     * @return true if any pair overlaps, false otherwise
     */
    public static boolean anyOverlap(Collection<Section> sections) {
        if (sections == null || sections.isEmpty()) return false;
        var list = sections.toArray(new Section[0]);
        for (int i = 0; i < list.length; i++) {
            for (int j = i + 1; j < list.length; j++) {
                if (overlaps(list[i], list[j])) return true;
            }
        }
        return false;
    }

    /**
     * Checks if a section's start time is at or after the earliest acceptable start time.
     *
     * @param s the section to check
     * @param earliest the earliest acceptable start time (null for no constraint)
     * @return true if the section meets the constraint, false otherwise
     */
    public static boolean isWithinEarliestStart(Section s, java.time.LocalTime earliest) {
        if (earliest == null || s == null) return true;
        return !s.getStart().isBefore(earliest);
    }
}
