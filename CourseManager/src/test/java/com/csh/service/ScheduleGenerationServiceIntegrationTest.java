package com.csh.service;

import com.csh.dto.GenerateRequestDTO;
import com.csh.dto.ScheduleDTO;
import com.csh.dto.SelectedCourseDTO;
import com.csh.dto.UserPreferencesDTO;
import com.csh.model.Course;
import com.csh.model.Section;
import com.csh.repository.InMemoryCatalogRepository;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScheduleGenerationServiceIntegrationTest {

    @Test
    void respectsConstraintsAndUnavailableSections() {
        Section a1 = section("A1", EnumSet.of(DayOfWeek.MONDAY), 9, 0, 10, 0, false);
        Section a2 = section("A2", EnumSet.of(DayOfWeek.MONDAY), 11, 0, 12, 0, false);
        Course courseA = new Course("A", "Course A", "Prof A", List.of(a1, a2));

        Section b1 = section("B1", EnumSet.of(DayOfWeek.MONDAY), 10, 0, 11, 0, false); // conflicts & consecutive with A1
        Section b2 = section("B2", EnumSet.of(DayOfWeek.MONDAY), 13, 0, 14, 0, false);
        Course courseB = new Course("B", "Course B", "Prof B", List.of(b1, b2));

        ScheduleGenerationService service = serviceWithCourses(List.of(courseA, courseB));

        GenerateRequestDTO request = new GenerateRequestDTO();
        request.selections = List.of(selection("A", List.of("A1")), selection("B", List.of())); // mark A1 unavailable
        UserPreferencesDTO prefs = new UserPreferencesDTO();
        prefs.earliestStart = LocalTime.of(9, 0);
        prefs.maxDailyDuration = Duration.ofHours(6);
        prefs.avoidConsecutive = true;
        request.preferences = prefs;

        var response = service.generate(request);
        assertEquals(1, response.schedules.size());
        ScheduleDTO only = response.schedules.get(0);
        assertTrue(only.blocks.stream().noneMatch(b -> "A1".equals(b.sectionId)));
        assertTrue(response.issues.isEmpty());
    }

    @Test
    void generatesWithinThreeSecondsForTenCourses() {
        List<Course> courses = new ArrayList<>();
        List<SelectedCourseDTO> selections = new ArrayList<>();
        DayOfWeek[] days = DayOfWeek.values();

        for (int i = 0; i < 10; i++) {
            DayOfWeek day = days[i % days.length];
            Section s1 = section("S" + i + "A", EnumSet.of(day), 9 + (i % 3), 0, 10 + (i % 3), 0, false);
            Section s2 = section("S" + i + "B", EnumSet.of(day), 12 + (i % 3), 0, 13 + (i % 3), 0, false);
            Course c = new Course("C" + i, "Course " + i, "Prof " + i, List.of(s1, s2));
            courses.add(c);
            selections.add(selection("C" + i, List.of())); // no unavailable
        }

        ScheduleGenerationService service = serviceWithCourses(courses);
        GenerateRequestDTO request = new GenerateRequestDTO();
        request.selections = selections;
        UserPreferencesDTO prefs = new UserPreferencesDTO();
        prefs.avoidConsecutive = false;
        request.preferences = prefs;

        var response = assertTimeoutPreemptively(Duration.ofSeconds(3), () -> service.generate(request));
        assertTrue(response.schedules.size() > 0);
        assertTrue(response.schedules.size() <= 20); // capped in service
    }

    @Test
    void handlesInvalidAndDuplicateSelections() {
        Course c1 = new Course("EXIST101", "Exists", "Prof", List.of(section("E1", EnumSet.of(DayOfWeek.MONDAY), 9, 0, 10, 0, false)));
        ScheduleGenerationService service = serviceWithCourses(List.of(c1));

        GenerateRequestDTO request = new GenerateRequestDTO();
        request.selections = List.of(selection("EXIST101", List.of()), selection("EXIST101", List.of()), selection("MISSING", List.of()));

        var response = service.generate(request);

        assertTrue(response.issues.stream().anyMatch(m -> m.contains("Duplicate course")));
        assertTrue(response.issues.stream().anyMatch(m -> m.contains("Course not found")));
        assertEquals(1, response.schedules.size());

        assertThrows(IllegalArgumentException.class, () -> service.generate(new GenerateRequestDTO()));
    }

    private ScheduleGenerationService serviceWithCourses(List<Course> courses) {
        CatalogService catalog = new CatalogService(new InMemoryCatalogRepository(courses));
        return new ScheduleGenerationService(catalog);
    }

    private SelectedCourseDTO selection(String code, List<String> unavailable) {
        SelectedCourseDTO dto = new SelectedCourseDTO();
        dto.courseCode = code;
        dto.unavailableSectionIds = unavailable;
        return dto;
    }

    private Section section(String id, EnumSet<DayOfWeek> days, int sh, int sm, int eh, int em, boolean full) {
        return new Section(id, days, LocalTime.of(sh, sm), LocalTime.of(eh, em), full);
    }
}
