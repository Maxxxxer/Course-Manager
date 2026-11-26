package com.csh.repository;

import com.csh.dto.ScheduleDTO;
import com.csh.dto.ScheduledBlockDTO;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FileSavedScheduleRepositoryTest {

    @Test
    void readsExistingCsvIntoSchedules() throws Exception {
        Path temp = Files.createTempFile("schedules", ".csv");
        Files.writeString(temp, String.join("\n",
                "id,courseCodes,day,start,end,courseCode,sectionId",
                "SCH-001,\"CPSC110|CPSC210\",MONDAY,09:00,10:30,CPSC110,CPSC110-A",
                "SCH-001,\"CPSC110|CPSC210\",MONDAY,11:00,12:30,CPSC210,CPSC210-B",
                "SCH-002,STAT200,TUESDAY,10:00,11:00,STAT200,STAT200-A"
        ));

        var repo = new FileSavedScheduleRepository(temp);
        List<ScheduleDTO> schedules = repo.findAll();

        assertEquals(2, schedules.size());
        ScheduleDTO s1 = schedules.stream().filter(s -> s.id.equals("SCH-001")).findFirst().orElseThrow();
        assertEquals(List.of("CPSC110", "CPSC210"), s1.courseCodes);
        assertEquals(2, s1.blocks.size());
    }

    @Test
    void writesAndDeletesSchedules() throws Exception {
        Path temp = Files.createTempFile("schedules", ".csv");
        var repo = new FileSavedScheduleRepository(temp);

        ScheduleDTO schedule = new ScheduleDTO();
        schedule.id = "NEW-1";
        schedule.courseCodes = List.of("TEST101");
        ScheduledBlockDTO block = new ScheduledBlockDTO();
        block.day = DayOfWeek.WEDNESDAY;
        block.start = LocalTime.of(14, 0);
        block.end = LocalTime.of(15, 0);
        block.courseCode = "TEST101";
        block.sectionId = "T1";
        schedule.blocks = List.of(block);

        repo.save(schedule);

        List<ScheduleDTO> afterSave = repo.findAll();
        assertEquals(1, afterSave.size());
        assertEquals("NEW-1", afterSave.get(0).id);

        assertTrue(repo.deleteById("NEW-1"));
        assertTrue(repo.findAll().isEmpty());
    }
}
