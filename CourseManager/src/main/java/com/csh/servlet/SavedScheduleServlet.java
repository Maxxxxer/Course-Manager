package com.csh.servlet;

import com.csh.dto.ScheduleDTO;
import com.csh.errors.ApiError;
import com.csh.listener.AppContextListener;
import com.csh.service.SavedScheduleService;
import com.csh.util.GsonFactory;
import com.google.gson.Gson;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class SavedScheduleServlet extends HttpServlet {
    private transient SavedScheduleService savedScheduleService;
    private transient Gson gson;

    public SavedScheduleServlet() {}

    public SavedScheduleServlet(SavedScheduleService savedScheduleService, Gson gson) {
        this.savedScheduleService = savedScheduleService;
        this.gson = gson;
    }

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        if (savedScheduleService == null) {
            savedScheduleService = (SavedScheduleService) config.getServletContext().getAttribute(AppContextListener.ATTR_SAVED);
        }
        if (gson == null) {
            gson = (Gson) config.getServletContext().getAttribute(AppContextListener.ATTR_GSON);
            if (gson == null) gson = GsonFactory.create();
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.getWriter().write(gson.toJson(savedScheduleService.getAll()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        try (var reader = new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8)) {
            ScheduleDTO dto = gson.fromJson(reader, ScheduleDTO.class);
            ScheduleDTO saved = savedScheduleService.save(dto)
                    .orElseThrow(() -> new IllegalStateException("Failed to save schedule"));
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(gson.toJson(saved));
        } catch (IllegalArgumentException bad) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(gson.toJson(ApiError.of(400, bad.getMessage())));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(gson.toJson(ApiError.fromException(500, "Failed to save schedule", ex)));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        String path = req.getPathInfo();
        if (path == null || path.length() <= 1) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(gson.toJson(ApiError.of(400, "Schedule id is required")));
            return;
        }
        String id = path.substring(1);
        boolean deleted = savedScheduleService.deleteById(id);
        if (!deleted) {
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().write(gson.toJson(ApiError.of(404, "Schedule not found: " + id)));
            return;
        }
        resp.setStatus(HttpServletResponse.SC_NO_CONTENT);
    }
}
