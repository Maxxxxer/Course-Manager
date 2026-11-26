package com.csh.repository;

import com.csh.model.Course;
import com.csh.model.Section;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * CSV-backed catalog repository. Reads the file on every call (hot reload).
 *
 * <p>CSV Format:
 * <ul>
 * <li>Columns: courseCode,courseName,instructor,sectionId,days,start,end,isFull</li>
 * <li>days: pipe-separated DayOfWeek (e.g., MONDAY|WEDNESDAY)</li>
 * <li>isFull: true|false (optional, defaults false)</li>
 * </ul>
 *
 * <p>Thread-safety: This implementation is not thread-safe for concurrent reads.
 * File I/O is performed synchronously on each call to loadCurrentSemester.
 */
public class FileCatalogRepository implements CatalogRepository {
    private static final Logger LOG = Logger.getLogger(FileCatalogRepository.class.getName());

    private final Path file;

    /**
     * Constructs a FileCatalogRepository that reads from the specified file.
     *
     * @param file the path to the CSV file containing course data
     */
    public FileCatalogRepository(Path file) {
        this.file = file;
    }

    /**
     * {@inheritDoc}
     *
     * <p>Reads the CSV file each time this method is called, enabling hot reload
     * of course data without restarting the application.
     *
     * @return the list of courses parsed from the CSV file, or an empty list if
     *         the file doesn't exist or an error occurs
     */
    @Override
    public List<Course> loadCurrentSemester() {
        if (!Files.exists(file)) {
            LOG.warning(() -> "Courses file not found at " + file + ", returning empty catalog");
            return List.of();
        }

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            reader.readLine(); // skip header
            Map<String, Course> courses = new LinkedHashMap<>();
            Map<String, Section> sections = new LinkedHashMap<>();

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                List<String> cols = parseCsv(line);
                if (cols.isEmpty()) continue;

                String courseCode = get(cols, 0);
                String courseName = get(cols, 1);
                String instructor = get(cols, 2);
                String sectionId = get(cols, 3);
                String days = get(cols, 4);
                String start = get(cols, 5);
                String end = get(cols, 6);
                String isFull = get(cols, 7);

                if (courseCode.isBlank() || sectionId.isBlank() || days.isBlank() || start.isBlank() || end.isBlank()) {
                    continue;
                }

                Course course = courses.computeIfAbsent(courseCode, code ->
                        new Course(code, defaultIfBlank(courseName, "Course " + code), instructor, new ArrayList<>()));
                if (course.getName() == null || course.getName().isBlank()) {
                    course.setName(defaultIfBlank(courseName, "Course " + courseCode));
                }
                if (course.getInstructor() == null || course.getInstructor().isBlank()) {
                    course.setInstructor(instructor);
                }

                String sectionKey = courseCode + "::" + sectionId;
                Section section = sections.computeIfAbsent(sectionKey, k -> {
                    Section s = new Section();
                    s.setId(sectionId);
                    s.setDays(parseDays(days));
                    s.setStart(parseTime(start));
                    s.setEnd(parseTime(end));
                    s.setFull(Boolean.parseBoolean(isFull));
                    return s;
                });

                if (!course.getSections().contains(section)) {
                    course.getSections().add(section);
                }
            }
            return new ArrayList<>(courses.values());
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Failed to load courses from " + file, ex);
            return List.of();
        }
    }

    private Set<DayOfWeek> parseDays(String days) {
        EnumSet<DayOfWeek> result = EnumSet.noneOf(DayOfWeek.class);
        for (String part : days.split("\\|")) {
            if (part == null || part.isBlank()) continue;
            result.add(DayOfWeek.valueOf(part.trim()));
        }
        return result;
    }

    private LocalTime parseTime(String time) {
        return time == null || time.isBlank() ? null : LocalTime.parse(time.trim());
    }

    private List<String> parseCsv(String line) {
        List<String> cols = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"' && (i == 0 || line.charAt(i - 1) != '\\')) {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                cols.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        cols.add(current.toString());
        return cols;
    }

    private String get(List<String> cols, int idx) {
        return idx < cols.size() ? cols.get(idx) : "";
    }

    private String defaultIfBlank(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
