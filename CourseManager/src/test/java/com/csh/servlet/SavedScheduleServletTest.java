package com.csh.servlet;

import com.csh.dto.ScheduleDTO;
import com.csh.service.SavedScheduleService;
import com.csh.util.GsonFactory;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import javax.servlet.ReadListener;
import javax.servlet.ServletInputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class SavedScheduleServletTest {

    @Test
    void savesAndDeletesSchedule() throws Exception {
        SavedScheduleService service = new SavedScheduleService(new com.csh.repository.InMemorySavedScheduleRepository());
        Gson gson = GsonFactory.create();
        SavedScheduleServlet servlet = new SavedScheduleServlet(service, gson);

        ScheduleDTO scheduleDTO = new ScheduleDTO();
        scheduleDTO.courseCodes = List.of("A", "B");
        String body = gson.toJson(scheduleDTO);

        HttpServletRequest postReq = mock(HttpServletRequest.class);
        HttpServletResponse postResp = mock(HttpServletResponse.class);
        when(postReq.getInputStream()).thenReturn(new MockServletInputStream(new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8))));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8), true);
        when(postResp.getWriter()).thenReturn(writer);

        servlet.doPost(postReq, postResp);
        writer.flush();
        verify(postResp).setStatus(HttpServletResponse.SC_CREATED);

        ScheduleDTO saved = gson.fromJson(baos.toString(StandardCharsets.UTF_8), ScheduleDTO.class);

        HttpServletRequest getReq = mock(HttpServletRequest.class);
        HttpServletResponse getResp = mock(HttpServletResponse.class);
        ByteArrayOutputStream getBaos = new ByteArrayOutputStream();
        PrintWriter getWriter = new PrintWriter(new OutputStreamWriter(getBaos, StandardCharsets.UTF_8), true);
        when(getResp.getWriter()).thenReturn(getWriter);

        servlet.doGet(getReq, getResp);
        getWriter.flush();
        verify(getResp).setStatus(HttpServletResponse.SC_OK);
        var list = gson.fromJson(getBaos.toString(StandardCharsets.UTF_8), List.class);
        assertEquals(1, list.size());

        HttpServletRequest deleteReq = mock(HttpServletRequest.class);
        HttpServletResponse deleteResp = mock(HttpServletResponse.class);
        when(deleteReq.getPathInfo()).thenReturn("/" + saved.id);

        servlet.doDelete(deleteReq, deleteResp);
        verify(deleteResp).setStatus(HttpServletResponse.SC_NO_CONTENT);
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
            // no-op
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }
    }
}
