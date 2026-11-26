package com.csh.repository;

import com.csh.dto.ScheduleDTO;
import com.csh.dto.ScheduledBlockDTO;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * CSV-backed repository storing one row per scheduled block for readability in spreadsheets.
 *
 * <p>CSV Format:
 * <ul>
 * <li>Header: id,courseCodes,day,start,end,courseCode,sectionId</li>
 * <li>courseCodes: pipe-separated list (e.g., CPSC110|STAT200)</li>
 * <li>rows without block data are allowed (empty day/start/end/courseCode/sectionId)</li>
 * </ul>
 *
 * <p>Thread-safety: This implementation uses read-write locks to ensure thread-safe
 * concurrent access to the underlying CSV file.
 */
public class FileSavedScheduleRepository implements SavedScheduleRepository {
    private final Path file;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    /**
     * Constructs a FileSavedScheduleRepository that persists to the specified file.
     * Creates the file and parent directories if they don't exist.
     *
     * @param file the path to the CSV file for storing schedule data
     * @throws IOException if the file cannot be created or initialized
     */
    public FileSavedScheduleRepository(Path file) throws IOException {
        this.file = file;
        initFile();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ScheduleDTO> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(readAll());
        } catch (IOException e) {
            return List.of();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<ScheduleDTO> findById(String id) {
        if (id == null || id.isBlank()) return Optional.empty();
        lock.readLock().lock();
        try {
            return readAll().stream().filter(s -> id.equals(s.id)).findFirst();
        } catch (IOException e) {
            return Optional.empty();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<ScheduleDTO> save(ScheduleDTO dto) {
        if (dto == null || dto.id == null || dto.id.isBlank()) return Optional.empty();
        lock.writeLock().lock();
        try {
            List<ScheduleDTO> all = readAll().stream()
                    .filter(existing -> !existing.id.equals(dto.id))
                    .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
            all.add(dto);
            writeAll(all);
            return Optional.of(dto);
        } catch (IOException e) {
            return Optional.empty();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean deleteById(String id) {
        if (id == null || id.isBlank()) return false;
        lock.writeLock().lock();
        try {
            List<ScheduleDTO> all = readAll();
            boolean removed = all.removeIf(s -> id.equals(s.id));
            if (removed) {
                writeAll(all);
            }
            return removed;
        } catch (IOException e) {
            return false;
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void initFile() throws IOException {
        if (Files.notExists(file) && file.getParent() != null) {
            Files.createDirectories(file.getParent() == null ? Path.of(".") : file.getParent());
        }
        if (!Files.exists(file) || Files.size(file) == 0) {
            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                writer.write("id,courseCodes,day,start,end,courseCode,sectionId");
                writer.newLine();
            }
        }
    }

    private List<ScheduleDTO> readAll() throws IOException {
        Map<String, ScheduleDTO> byId = new LinkedHashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { // header
                    first = false;
                    continue;
                }
                if (line.isBlank()) continue;
                List<String> cols = parseCsv(line);
                if (cols.isEmpty()) continue;
                String id = cols.get(0);
                if (id == null || id.isBlank()) continue;
                ScheduleDTO dto = byId.computeIfAbsent(id, k -> {
                    ScheduleDTO s = new ScheduleDTO();
                    s.id = k;
                    s.blocks = new ArrayList<>();
                    s.courseCodes = new ArrayList<>();
                    return s;
                });

                String codesCol = get(cols, 1);
                if (codesCol != null && !codesCol.isBlank()) {
                    Set<String> codes = new LinkedHashSet<>(dto.courseCodes == null ? List.of() : dto.courseCodes);
                    for (String code : codesCol.split("\\|")) {
                        if (!code.isBlank()) codes.add(code);
                    }
                    dto.courseCodes = new ArrayList<>(codes);
                }

                String day = get(cols, 2);
                if (day != null && !day.isBlank()) {
                    ScheduledBlockDTO block = new ScheduledBlockDTO();
                    block.day = DayOfWeek.valueOf(day);
                    block.start = parseTime(get(cols, 3));
                    block.end = parseTime(get(cols, 4));
                    block.courseCode = get(cols, 5);
                    block.sectionId = get(cols, 6);
                    if (dto.blocks == null) dto.blocks = new ArrayList<>();
                    dto.blocks.add(block);
                }
            }
        }
        return new ArrayList<>(byId.values());
    }

    private void writeAll(List<ScheduleDTO> schedules) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE)) {
            writer.write("id,courseCodes,day,start,end,courseCode,sectionId");
            writer.newLine();
            for (ScheduleDTO dto : schedules) {
                String courseCodes = dto.courseCodes == null ? "" : String.join("|", dto.courseCodes);
                if (dto.blocks == null || dto.blocks.isEmpty()) {
                    writer.write(String.join(",", escape(dto.id), escape(courseCodes), "", "", "", "", ""));
                    writer.newLine();
                    continue;
                }
                for (ScheduledBlockDTO block : dto.blocks) {
                    writer.write(String.join(",",
                            escape(dto.id),
                            escape(courseCodes),
                            escape(block.day == null ? "" : block.day.name()),
                            escape(block.start == null ? "" : block.start.toString()),
                            escape(block.end == null ? "" : block.end.toString()),
                            escape(block.courseCode == null ? "" : block.courseCode),
                            escape(block.sectionId == null ? "" : block.sectionId)
                    ));
                    writer.newLine();
                }
            }
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        boolean needQuotes = value.contains(",") || value.contains("\"") || value.contains("\n");
        String escaped = value.replace("\"", "\"\"");
        return needQuotes ? "\"" + escaped + "\"" : escaped;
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
                    i++; // skip escaped quote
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

    private LocalTime parseTime(String value) {
        return (value == null || value.isBlank()) ? null : LocalTime.parse(value);
    }
}
