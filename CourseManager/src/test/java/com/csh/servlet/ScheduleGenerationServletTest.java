package com.csh.servlet;

import com.csh.dto.GenerateRequestDTO;
import com.csh.dto.SelectedCourseDTO;
import com.csh.model.Course;
import com.csh.model.Section;
import com.csh.repository.InMemoryCatalogRepository;
import com.csh.service.CatalogService;
import com.csh.service.ScheduleGenerationService;
import com.csh.util.GsonFactory;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScheduleGenerationServletTest {

    @Test
    void generatesSchedulesThroughServlet() throws Exception {
        Section section = new Section("SCHED-1", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(10, 0), LocalTime.of(11, 0), false);
        Course course = new Course("SERV101", "Servlets 101", "Dr. Web", List.of(section));

        CatalogService catalogService = new CatalogService(new InMemoryCatalogRepository(List.of(course)));
        ScheduleGenerationService service = new ScheduleGenerationService(catalogService);
        Gson gson = GsonFactory.create();

        ScheduleGenerationServlet servlet = new ScheduleGenerationServlet(service, gson);

        GenerateRequestDTO dto = new GenerateRequestDTO();
        dto.selections = List.of(selection("SERV101"));

        String body = gson.toJson(dto, GenerateRequestDTO.class);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        when(request.getInputStream()).thenReturn(new MockServletInputStream(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8))));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8), true);
        when(response.getWriter()).thenReturn(writer);

        servlet.doPost(request, response);
        writer.flush();

        verify(response).setStatus(HttpServletResponse.SC_OK);
        Map<?, ?> payload = gson.fromJson(baos.toString(StandardCharsets.UTF_8), Map.class);
        assertTrue(((List<?>) payload.get("schedules")).size() >= 1);
    }

    private SelectedCourseDTO selection(String code) {
        SelectedCourseDTO dto = new SelectedCourseDTO();
        dto.courseCode = code;
        return dto;
    }

    private static class MockServletInputStream extends ServletInputStream {
        private final InputStream delegate;

        MockServletInputStream(InputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public boolean isFinished() {
            try {
                return delegate.available() == 0;
            } catch (IOException e) {
                return true;
            }
        }

        @Override
        public boolean isReady() {
            return true;
        }

        @Override
        public void setReadListener(ReadListener readListener) {
            // not needed for tests
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }
    }
}
