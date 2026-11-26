package com.csh.service;

import com.csh.dto.ScheduleDTO;
import com.csh.repository.FileSavedScheduleRepository;
import com.csh.repository.InMemorySavedScheduleRepository;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SavedScheduleServiceTest {

    @Test
    void savesListsAndDeletesSchedules() {
        SavedScheduleService service = new SavedScheduleService(new InMemorySavedScheduleRepository());
        ScheduleDTO dto = new ScheduleDTO();
        dto.courseCodes = List.of("C1", "C2");

        ScheduleDTO saved = service.save(dto).orElseThrow();
        assertTrue(saved.id != null && !saved.id.isBlank());

        assertEquals(1, service.getAll().size());
        assertTrue(service.deleteById(saved.id));
        assertEquals(0, service.getAll().size());
    }

    @Test
    void persistsSchedulesToCsvFile() throws Exception {
        Path temp = Files.createTempFile("saved-schedules", ".csv");
        var repo = new FileSavedScheduleRepository(temp);
        SavedScheduleService service = new SavedScheduleService(repo);

        ScheduleDTO dto = new ScheduleDTO();
        dto.courseCodes = List.of("X", "Y");
        dto.blocks = List.of();
        ScheduleDTO saved = service.save(dto).orElseThrow();
        assertTrue(Files.size(temp) > 0, "CSV file should not be empty after save");

        // Rehydrate via new repository to ensure persistence
        var repo2 = new FileSavedScheduleRepository(temp);
        SavedScheduleService service2 = new SavedScheduleService(repo2);
        var restored = service2.getAll();
        assertEquals(1, restored.size());
        assertEquals(saved.id, restored.get(0).id);
        assertEquals(dto.courseCodes, restored.get(0).courseCodes);

        assertTrue(service2.deleteById(saved.id));
        assertEquals(0, service2.getAll().size());
    }
}
