package com.csh.util;

import com.csh.model.Section;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TimeUtilsTest {

    @Test
    void detectsOverlap() {
        Section a = new Section("S1", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(10, 0), false);
        Section b = new Section("S2", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 30), LocalTime.of(10, 30), false);
        assertTrue(TimeUtils.overlaps(a, b));
    }

    @Test
    void detectsNoOverlapAcrossDays() {
        Section a = new Section("S1", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(10, 0), false);
        Section b = new Section("S2", EnumSet.of(DayOfWeek.TUESDAY), LocalTime.of(9, 0), LocalTime.of(10, 0), false);
        assertFalse(TimeUtils.overlaps(a, b));
        assertFalse(TimeUtils.anyOverlap(List.of(a, b)));
    }
}
