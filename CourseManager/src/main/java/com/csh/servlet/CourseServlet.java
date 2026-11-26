package com.csh.servlet;

import com.csh.errors.ApiError;
import com.csh.listener.AppContextListener;
import com.csh.service.CatalogService;
import com.csh.util.GsonFactory;
import com.google.gson.Gson;

import javax.servlet.ServletConfig;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet for course catalog operations.
 * Handles HTTP requests for retrieving available courses.
 */
public class CourseServlet extends HttpServlet {
    private transient CatalogService catalogService;
    private transient Gson gson;

    /**
     * Default constructor for servlet container instantiation.
     */
    public CourseServlet() {}

    /**
     * Constructor for dependency injection (used in testing).
     *
     * @param catalogService the catalog service
     * @param gson the Gson instance for JSON serialization
     */
    public CourseServlet(CatalogService catalogService, Gson gson) {
        this.catalogService = catalogService;
        this.gson = gson;
    }

    /**
     * Initializes the servlet by retrieving dependencies from the servlet context.
     *
     * @param config the servlet configuration
     * @throws ServletException if initialization fails
     */
    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        if (catalogService == null) {
            catalogService = (CatalogService) config.getServletContext().getAttribute(AppContextListener.ATTR_CATALOG);
        }
        if (gson == null) {
            gson = (Gson) config.getServletContext().getAttribute(AppContextListener.ATTR_GSON);
            if (gson == null) {
                gson = GsonFactory.create();
            }
        }
    }

    /**
     * Handles GET requests to retrieve all courses for the current semester.
     *
     * @param req the HTTP request
     * @param resp the HTTP response
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json");
        try (PrintWriter writer = resp.getWriter()) {
            writer.write(gson.toJson(catalogService.getCurrentSemesterCourses()));
            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (Exception ex) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(gson.toJson(ApiError.fromException(500, "Failed to load courses", ex)));
        }
    }
}
