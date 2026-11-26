package com.csh.servlet;

import com.csh.dto.ScheduleDTO;
import com.csh.dto.ScheduledBlockDTO;
import com.csh.repository.InMemorySavedScheduleRepository;
import com.csh.service.SavedScheduleService;
import com.csh.util.GsonFactory;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScheduleExportServletTest {

    @Test
    void exportsSavedScheduleAsText() throws Exception {
        SavedScheduleService service = new SavedScheduleService(new InMemorySavedScheduleRepository());
        Gson gson = GsonFactory.create();

        ScheduleDTO dto = new ScheduleDTO();
        dto.courseCodes = List.of("CS101");
        ScheduledBlockDTO block = new ScheduledBlockDTO();
        block.day = DayOfWeek.MONDAY;
        block.start = LocalTime.of(9, 0);
        block.end = LocalTime.of(10, 0);
        block.courseCode = "CS101";
        block.sectionId = "A1";
        dto.blocks = List.of(block);
        String savedId = service.save(dto).orElseThrow().id;

        ScheduleExportServlet servlet = new ScheduleExportServlet(service, gson);
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        when(request.getParameter("id")).thenReturn(savedId);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8), true);
        when(response.getWriter()).thenReturn(writer);

        servlet.doGet(request, response);
        writer.flush();

        verify(response).setStatus(HttpServletResponse.SC_OK);
        assertTrue(baos.toString(StandardCharsets.UTF_8).contains("CS101"));
        assertTrue(baos.toString(StandardCharsets.UTF_8).contains("MONDAY"));
        verify(response).setContentType("text/plain");
    }
}
