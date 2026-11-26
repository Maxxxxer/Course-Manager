package com.csh.service;

import com.csh.dto.GenerateRequestDTO;
import com.csh.dto.SelectedCourseDTO;
import com.csh.dto.UserPreferencesDTO;
import com.csh.model.Course;
import com.csh.model.Section;
import com.csh.repository.InMemoryCatalogRepository;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleGenerationServiceTest {

    @Test
    void generatesOnlyNonConflictingSchedules() {
        Section c1s1 = new Section("A1", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(10, 0), false);
        Course course1 = new Course("COURSE1", "Course One", "Prof A", List.of(c1s1));

        Section c2s1 = new Section("B1", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 30), LocalTime.of(10, 30), false); // conflict
        Section c2s2 = new Section("B2", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(10, 30), LocalTime.of(11, 30), false); // no conflict
        Course course2 = new Course("COURSE2", "Course Two", "Prof B", List.of(c2s1, c2s2));

        CatalogService catalogService = new CatalogService(new InMemoryCatalogRepository(List.of(course1, course2)));
        ScheduleGenerationService generationService = new ScheduleGenerationService(catalogService);

        GenerateRequestDTO req = new GenerateRequestDTO();
        req.selections = List.of(selection("COURSE1"), selection("COURSE2"));
        req.preferences = new UserPreferencesDTO();

        var result = generationService.generate(req);
        assertEquals(1, result.schedules.size(), "Only the non-conflicting combination should remain");

        var blocks = result.schedules.get(0).blocks;
        Set<String> sectionIds = blocks.stream().map(b -> b.sectionId).collect(Collectors.toSet());
        assertTrue(sectionIds.contains("A1"));
        assertTrue(sectionIds.contains("B2"));
    }

    @Test
    void respectsEarliestStartConstraint() {
        Section morning = new Section("EARLY", EnumSet.of(DayOfWeek.TUESDAY), LocalTime.of(8, 0), LocalTime.of(9, 0), false);
        Section midMorning = new Section("LATE", EnumSet.of(DayOfWeek.TUESDAY), LocalTime.of(9, 30), LocalTime.of(10, 30), false);
        Course course = new Course("COURSE3", "Course Three", "Prof C", List.of(morning, midMorning));

        CatalogService catalogService = new CatalogService(new InMemoryCatalogRepository(List.of(course)));
        ScheduleGenerationService generationService = new ScheduleGenerationService(catalogService);

        GenerateRequestDTO req = new GenerateRequestDTO();
        req.selections = List.of(selection("COURSE3"));
        UserPreferencesDTO prefs = new UserPreferencesDTO();
        prefs.earliestStart = LocalTime.of(9, 0);
        req.preferences = prefs;

        var result = generationService.generate(req);
        assertEquals(1, result.schedules.size(), "Only sections respecting earliest start should be used");
        var blocks = result.schedules.get(0).blocks;
        assertEquals("LATE", blocks.get(0).sectionId);
    }

    private SelectedCourseDTO selection(String code) {
        SelectedCourseDTO dto = new SelectedCourseDTO();
        dto.courseCode = code;
        return dto;
    }
}
