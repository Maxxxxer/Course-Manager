package com.csh.servlet;

import com.csh.errors.ApiError;
import com.csh.listener.AppContextListener;
import com.csh.service.SavedScheduleService;
import com.google.gson.Gson;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

public class ScheduleExportServlet extends HttpServlet {
    private transient Gson gson;
    private transient SavedScheduleService savedScheduleService;

    public ScheduleExportServlet() {}

    public ScheduleExportServlet(SavedScheduleService savedScheduleService, Gson gson) {
        this.savedScheduleService = savedScheduleService;
        this.gson = gson;
    }

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        if (gson == null) {
            gson = (Gson) config.getServletContext().getAttribute(AppContextListener.ATTR_GSON);
        }
        if (savedScheduleService == null) {
            savedScheduleService = (SavedScheduleService) config.getServletContext().getAttribute(AppContextListener.ATTR_SAVED);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding(StandardCharsets.UTF_8.name());
        try {
            String id = req.getParameter("id");
            if (id == null || id.isBlank()) {
                resp.setContentType("application/json");
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(gson.toJson(ApiError.of(400, "Schedule id is required for export")));
                return;
            }

            var scheduleOpt = savedScheduleService == null ? null : savedScheduleService.findById(id);
            if (scheduleOpt == null || scheduleOpt.isEmpty()) {
                resp.setContentType("application/json");
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write(gson.toJson(ApiError.of(404, "Schedule not found: " + id)));
                return;
            }

            var schedule = scheduleOpt.get();
            String filename = "schedule-" + id.replaceAll("[^a-zA-Z0-9._-]", "_") + ".txt";
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + filename + "\"");
            resp.setContentType("text/plain");
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(renderSchedule(schedule));
        } catch (Exception ex) {
            resp.setContentType("application/json");
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(gson.toJson(ApiError.fromException(500, "Export failed", ex)));
        }
    }

    private String renderSchedule(com.csh.dto.ScheduleDTO schedule) {
        StringBuilder sb = new StringBuilder();
        sb.append("Schedule: ").append(nullToBlank(schedule.id)).append('\n');
        if (schedule.courseCodes != null && !schedule.courseCodes.isEmpty()) {
            sb.append("Courses: ").append(String.join(", ", schedule.courseCodes)).append('\n');
        }
        sb.append("Blocks:\n");
        if (schedule.blocks == null || schedule.blocks.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
            schedule.blocks.forEach(b -> sb.append("  ")
                    .append(nullToBlank(b.day))
                    .append(" ")
                    .append(b.start == null ? "??" : fmt.format(b.start))
                    .append("-")
                    .append(b.end == null ? "??" : fmt.format(b.end))
                    .append(" | course=")
                    .append(nullToBlank(b.courseCode))
                    .append(" section=")
                    .append(nullToBlank(b.sectionId))
                    .append('\n'));
        }
        return sb.toString();
    }

    private String nullToBlank(Object value) {
        return value == null ? "" : value.toString();
    }
}
