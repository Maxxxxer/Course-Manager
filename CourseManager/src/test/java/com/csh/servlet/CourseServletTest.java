package com.csh.servlet;

import com.csh.model.Course;
import com.csh.model.Section;
import com.csh.repository.InMemoryCatalogRepository;
import com.csh.service.CatalogService;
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
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CourseServletTest {

    @Test
    void getCoursesReturnsJsonList() throws Exception {
        Section section = new Section("TEST-1", EnumSet.of(DayOfWeek.MONDAY), LocalTime.of(9, 0), LocalTime.of(10, 0), false);
        Course course = new Course("TEST101", "Test Course", "Dr. Test", List.of(section));
        CatalogService catalogService = new CatalogService(new InMemoryCatalogRepository(List.of(course)));
        Gson gson = GsonFactory.create();

        CourseServlet servlet = new CourseServlet(catalogService, gson);

        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8), true);
        when(response.getWriter()).thenReturn(writer);

        servlet.doGet(request, response);

        verify(response).setContentType("application/json");
        verify(response).setStatus(HttpServletResponse.SC_OK);

        String json = baos.toString(StandardCharsets.UTF_8);
        var list = gson.fromJson(json, List.class);
        assertEquals(1, list.size());
    }
}
