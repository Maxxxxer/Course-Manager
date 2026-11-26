package com.csh.servlet;

import com.csh.dto.GenerateRequestDTO;
import com.csh.errors.ApiError;
import com.csh.listener.AppContextListener;
import com.csh.service.ScheduleGenerationService;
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

/**
 * Servlet for schedule generation operations.
 * Handles HTTP POST requests to generate course schedules based on user selections and preferences.
 */
public class ScheduleGenerationServlet extends HttpServlet {
    private transient ScheduleGenerationService generationService;
    private transient Gson gson;

    /**
     * Default constructor for servlet container instantiation.
     */
    public ScheduleGenerationServlet() {}

    /**
     * Constructor for dependency injection (used in testing).
     *
     * @param generationService the schedule generation service
     * @param gson the Gson instance for JSON serialization
     */
    public ScheduleGenerationServlet(ScheduleGenerationService generationService, Gson gson) {
        this.generationService = generationService;
        this.gson = gson;
    }

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        if (generationService == null) {
            generationService = (ScheduleGenerationService) config.getServletContext().getAttribute(AppContextListener.ATTR_GENERATION);
        }
        if (gson == null) {
            gson = (Gson) config.getServletContext().getAttribute(AppContextListener.ATTR_GSON);
            if (gson == null) gson = GsonFactory.create();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        // Request flow: deserialize GenerateRequestDTO -> invoke generation service -> serialize response/ApiError.
        try (var reader = new InputStreamReader(req.getInputStream(), StandardCharsets.UTF_8)) {
            GenerateRequestDTO dto = gson.fromJson(reader, GenerateRequestDTO.class);
            var result = generationService.generate(dto);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(gson.toJson(result));
        } catch (IllegalArgumentException badRequest) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(gson.toJson(ApiError.of(400, badRequest.getMessage())));
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(gson.toJson(ApiError.fromException(500, "Failed to generate schedules", ex)));
        }
    }
}
