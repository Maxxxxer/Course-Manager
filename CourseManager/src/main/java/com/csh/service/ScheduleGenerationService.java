package com.csh.service;

import com.csh.dto.GenerateRequestDTO;
import com.csh.dto.GenerateResponseDTO;
import com.csh.dto.SelectedCourseDTO;
import com.csh.dto.UserPreferencesDTO;
import com.csh.model.Course;
import com.csh.model.Schedule;
import com.csh.model.ScheduledBlock;
import com.csh.model.Section;
import com.csh.model.UserPreferences;
import com.csh.util.DtoMapper;
import com.csh.util.TimeUtils;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service layer for schedule generation.
 * Uses backtracking with bitmask optimization to generate valid course schedules
 * that satisfy user constraints.
 *
 * <p>Algorithm: Depth-first search with constraint validation at each step.
 * Time slots are represented as bitmasks (30-minute intervals) for O(1) conflict detection.
 *
 * <p>Performance target: <= 3 seconds for <= 10 courses (NFR1.1).
 */
public class ScheduleGenerationService {

    private static final int MAX_RESULTS = 20;
    private static final Duration LONG_BREAK_THRESHOLD = Duration.ofHours(2); // avoid idle > 2h when requested

    private final CatalogService catalogService;

    /**
     * Constructs a ScheduleGenerationService with the specified catalog service.
     *
     * @param catalogService the catalog service for retrieving course data
     */
    public ScheduleGenerationService(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    /**
     * Generates course schedules based on user selections and preferences.
     * Validates time conflicts, unavailable/full sections, and user constraints.
     *
     * @param request the generation request containing course selections and preferences
     * @return the generation response with valid schedules and any issues encountered
     * @throws IllegalArgumentException if request is null or contains no course selections
     */
    public GenerateResponseDTO generate(GenerateRequestDTO request) {
        if (request == null || request.selections == null || request.selections.isEmpty()) {
            throw new IllegalArgumentException("At least one course selection is required");
        }

        UserPreferences prefs = toPrefs(request.preferences);
        GenerateResponseDTO response = new GenerateResponseDTO();

        List<CandidateCourse> candidates = buildCandidates(request.selections, response);
        if (candidates.isEmpty()) {
            response.issues.add("No valid course sections to schedule");
            return response;
        }

        long[] dayMasks = new long[7]; // index: DayOfWeek.getValue() - 1
        Duration[] busyPerDay = new Duration[7];
        LocalTime[] earliest = new LocalTime[7];
        LocalTime[] latest = new LocalTime[7];
        Arrays.fill(busyPerDay, Duration.ZERO);

        // TODO: parallelize backtracking with streams/ForkJoin if higher performance is needed.
        backtrack(0, candidates, new ArrayList<>(), prefs, dayMasks, busyPerDay, earliest, latest, response);

        if (response.schedules.isEmpty()) {
            response.issues.add("No schedules found matching your preferences.");
        }
        return response;
    }

    private void backtrack(int courseIndex,
                           List<CandidateCourse> candidates,
                           List<SectionChoice> chosen,
                           UserPreferences prefs,
                           long[] dayMasks,
                           Duration[] busyPerDay,
                           LocalTime[] earliest,
                           LocalTime[] latest,
                           GenerateResponseDTO response) {
        // DFS over candidate courses; bitmasks track 30-min slots per day to detect conflicts in O(1).
        if (response.schedules.size() >= MAX_RESULTS) {
            return; // default pagination 0-19 (20 results)
        }
        if (courseIndex == candidates.size()) {
            response.schedules.add(DtoMapper.toDto(buildSchedule(chosen)));
            return;
        }

        CandidateCourse course = candidates.get(courseIndex);
        for (Section section : course.availableSections) {
            SectionMask mask = SectionMask.of(section);
            if (!passesConstraints(section, mask, prefs, dayMasks, busyPerDay, earliest, latest)) {
                continue;
            }
            applySection(mask, dayMasks, busyPerDay, earliest, latest, true);
            chosen.add(new SectionChoice(course.courseCode, section));
            backtrack(courseIndex + 1, candidates, chosen, prefs, dayMasks, busyPerDay, earliest, latest, response);
            chosen.remove(chosen.size() - 1);
            applySection(mask, dayMasks, busyPerDay, earliest, latest, false);
        }
    }

    private boolean passesConstraints(Section section,
                                      SectionMask mask,
                                      UserPreferences prefs,
                                      long[] dayMasks,
                                      Duration[] busyPerDay,
                                      LocalTime[] earliest,
                                      LocalTime[] latest) {
        // Validates time conflicts and user preferences before committing the section into the schedule.
        if (!TimeUtils.isWithinEarliestStart(section, prefs.getEarliestStart())) {
            return false;
        }
        for (DayOfWeek day : section.getDays()) {
            int idx = dayIndex(day);
            long existing = dayMasks[idx];
            long candidateMask = mask.masks[idx];
            if ((existing & candidateMask) != 0) {
                return false; // direct overlap
            }
            if (prefs.isAvoidConsecutive()) {
                long adjacency = (candidateMask << 1) | (candidateMask >> 1);
                if ((adjacency & existing) != 0) {
                    return false; // back-to-back not allowed
                }
            }
            Duration newBusy = busyPerDay[idx].plus(mask.durations[idx]);
            if (prefs.getMaxDailyDuration() != null && newBusy.compareTo(prefs.getMaxDailyDuration()) > 0) {
                return false;
            }
            if (prefs.isAvoidLongBreaks()) {
                LocalTime newEarliest = earliest[idx] == null ? section.getStart() : earliest[idx].isBefore(section.getStart()) ? earliest[idx] : section.getStart();
                LocalTime newLatest = latest[idx] == null ? section.getEnd() : latest[idx].isAfter(section.getEnd()) ? latest[idx] : section.getEnd();
                Duration span = Duration.between(newEarliest, newLatest);
                Duration idle = span.minus(newBusy);
                if (idle.compareTo(LONG_BREAK_THRESHOLD) > 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private void applySection(SectionMask mask,
                              long[] dayMasks,
                              Duration[] busyPerDay,
                              LocalTime[] earliest,
                              LocalTime[] latest,
                              boolean add) {
        // Updates the bitmask/duration aggregates when adding or removing a section during search.
        for (DayOfWeek day : DayOfWeek.values()) {
            int idx = dayIndex(day);
            long m = mask.masks[idx];
            if (m == 0) continue;
            if (add) {
                dayMasks[idx] |= m;
                busyPerDay[idx] = busyPerDay[idx].plus(mask.durations[idx]);
                earliest[idx] = earliest[idx] == null ? mask.starts[idx] : earliest[idx].isBefore(mask.starts[idx]) ? earliest[idx] : mask.starts[idx];
                latest[idx] = latest[idx] == null ? mask.ends[idx] : latest[idx].isAfter(mask.ends[idx]) ? latest[idx] : mask.ends[idx];
            } else {
                dayMasks[idx] &= ~m;
                busyPerDay[idx] = busyPerDay[idx].minus(mask.durations[idx]);
                // For simplicity, we recompute earliest/latest lazily when needed after removal
                earliest[idx] = null;
                latest[idx] = null;
            }
        }
        if (!add) {
            // Recompute earliest/latest when removing to keep logic correct
            recomputeTimes(dayMasks, busyPerDay, earliest, latest);
        }
    }

    private void recomputeTimes(long[] dayMasks,
                                Duration[] busyPerDay,
                                LocalTime[] earliest,
                                LocalTime[] latest) {
        // When a section is removed, we rebuild earliest/latest from mask representation.
        for (int i = 0; i < dayMasks.length; i++) {
            long mask = dayMasks[i];
            if (mask == 0L) {
                earliest[i] = null;
                latest[i] = null;
                busyPerDay[i] = busyPerDay[i] == null ? Duration.ZERO : busyPerDay[i];
                continue;
            }
            int firstSlot = Long.numberOfTrailingZeros(mask);
            int lastSlot = 63 - Long.numberOfLeadingZeros(mask);
            earliest[i] = slotToTime(firstSlot);
            latest[i] = slotToTime(lastSlot + 1);
        }
    }

    private Schedule buildSchedule(List<SectionChoice> chosen) {
        List<ScheduledBlock> blocks = new ArrayList<>();
        List<String> courseCodes = new ArrayList<>();
        for (SectionChoice choice : chosen) {
            courseCodes.add(choice.courseCode);
            for (DayOfWeek day : choice.section.getDays()) {
                blocks.add(new ScheduledBlock(day, choice.section.getStart(), choice.section.getEnd(), choice.courseCode, choice.section.getId()));
            }
        }
        return new Schedule(null, blocks, courseCodes);
    }

    private List<CandidateCourse> buildCandidates(List<SelectedCourseDTO> selections, GenerateResponseDTO response) {
        List<CandidateCourse> result = new ArrayList<>();
        Set<String> seenCourses = new HashSet<>();
        for (SelectedCourseDTO sel : selections) {
            if (sel == null || sel.courseCode == null) continue;
            if (!seenCourses.add(sel.courseCode.toUpperCase())) {
                response.issues.add("Duplicate course ignored: " + sel.courseCode);
                continue;
            }
            Course course = catalogService.findCourse(sel.courseCode).orElse(null);
            if (course == null) {
                response.issues.add("Course not found: " + sel.courseCode);
                continue;
            }
            Set<String> unavailable = sel.unavailableSectionIds == null ? Set.of() :
                    sel.unavailableSectionIds.stream().filter(Objects::nonNull).collect(Collectors.toSet());
            List<Section> availableSections = course.getSections().stream()
                    .filter(s -> !s.isFull())
                    .filter(s -> !unavailable.contains(s.getId()))
                    .collect(Collectors.toList());
            if (availableSections.isEmpty()) {
                response.issues.add("No available sections for " + course.getCode());
                continue;
            }
            result.add(new CandidateCourse(course.getCode(), availableSections));
        }
        return result;
    }

    private static int dayIndex(DayOfWeek day) {
        return day.getValue() - 1; // Monday -> 0
    }

    private static int toSlot(LocalTime time) {
        return time.getHour() * 2 + (time.getMinute() >= 30 ? 1 : 0);
    }

    private static LocalTime slotToTime(int slot) {
        int hour = slot / 2;
        int minute = (slot % 2) * 30;
        return LocalTime.of(hour, minute);
    }

    private UserPreferences toPrefs(UserPreferencesDTO dto) {
        if (dto == null) {
            return new UserPreferences(null, null, false, false);
        }
        return new UserPreferences(dto.earliestStart, dto.maxDailyDuration, dto.avoidConsecutive, dto.avoidLongBreaks);
    }

    private static class CandidateCourse {
        private final String courseCode;
        private final List<Section> availableSections;

        CandidateCourse(String courseCode, List<Section> availableSections) {
            this.courseCode = courseCode;
            this.availableSections = availableSections;
        }
    }

    private static class SectionChoice {
        private final String courseCode;
        private final Section section;

        SectionChoice(String courseCode, Section section) {
            this.courseCode = courseCode;
            this.section = section;
        }
    }

    private static class SectionMask {
        private final long[] masks = new long[7];
        private final Duration[] durations = new Duration[7];
        private final LocalTime[] starts = new LocalTime[7];
        private final LocalTime[] ends = new LocalTime[7];

        private SectionMask() {
            Arrays.fill(durations, Duration.ZERO);
        }

        static SectionMask of(Section section) {
            SectionMask mask = new SectionMask();
            if (section == null) return mask;
            for (DayOfWeek day : section.getDays()) {
                int idx = dayIndex(day);
                int startSlot = toSlot(section.getStart());
                int endSlot = toSlot(section.getEnd());
                // Each bit = one 30-minute slot from 00:00; enables fast overlap checks.
                long value = 0L;
                for (int i = startSlot; i < endSlot; i++) {
                    value |= (1L << i);
                }
                mask.masks[idx] = value;
                mask.durations[idx] = Duration.between(section.getStart(), section.getEnd());
                mask.starts[idx] = section.getStart();
                mask.ends[idx] = section.getEnd();
            }
            return mask;
        }
    }
}
