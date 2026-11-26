package com.csh.listener;

import com.csh.repository.CatalogRepository;
import com.csh.repository.FileCatalogRepository;
import com.csh.repository.FileSavedScheduleRepository;
import com.csh.repository.InMemoryCatalogRepository;
import com.csh.repository.SavedScheduleRepository;
import com.csh.service.CatalogService;
import com.csh.service.ScheduleGenerationService;
import com.csh.service.SavedScheduleService;
import com.csh.util.GsonFactory;
import com.google.gson.Gson;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servlet context listener for application initialization.
 * Configures and registers shared services (Gson, repositories, services)
 * in the servlet context for dependency injection across servlets.
 *
 * <p>Initialization includes:
 * <ul>
 * <li>Creating a configured Gson instance</li>
 * <li>Building catalog and schedule repositories (file-backed or in-memory fallback)</li>
 * <li>Instantiating service layer components</li>
 * <li>Registering all dependencies in servlet context attributes</li>
 * </ul>
 */
@WebListener
public class AppContextListener implements ServletContextListener {
    /** Servlet context attribute key for Gson instance. */
    public static final String ATTR_GSON = "csh.gson";

    /** Servlet context attribute key for CatalogService. */
    public static final String ATTR_CATALOG = "csh.catalogService";

    /** Servlet context attribute key for ScheduleGenerationService. */
    public static final String ATTR_GENERATION = "csh.generationService";

    /** Servlet context attribute key for SavedScheduleService. */
    public static final String ATTR_SAVED = "csh.savedScheduleService";

    private static final Logger LOG = Logger.getLogger(AppContextListener.class.getName());

    /**
     * Initializes the application context by creating and registering all shared services.
     *
     * @param sce the servlet context event
     */
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext ctx = sce.getServletContext();

        Gson gson = GsonFactory.create();

        CatalogRepository catalogRepository = buildCatalogRepository(ctx);
        SavedScheduleRepository savedRepository = buildSavedScheduleRepository(ctx, gson);

        CatalogService catalogService = new CatalogService(catalogRepository);
        ScheduleGenerationService generationService = new ScheduleGenerationService(catalogService);
        SavedScheduleService savedScheduleService = new SavedScheduleService(savedRepository);

        // Expose shared, long-lived services & Gson on the servlet context so every servlet can fetch the same instances
        // instead of re-creating them per request. This keeps state (catalog, saved schedules) consistent and avoids
        // redundant file reads/writes.
        ctx.setAttribute(ATTR_GSON, gson);
        ctx.setAttribute(ATTR_CATALOG, catalogService);
        ctx.setAttribute(ATTR_GENERATION, generationService);
        ctx.setAttribute(ATTR_SAVED, savedScheduleService);

        int courseCount = catalogRepository.loadCurrentSemester().size();
        LOG.info(() -> "Application context initialized with " + courseCount + " courses; saved schedules stored at "
                + savedRepository.getClass().getSimpleName());
    }

    private SavedScheduleRepository buildSavedScheduleRepository(ServletContext ctx, Gson gson) {
        try {
            String configured = ctx.getInitParameter("savedScheduleFile");
            Path path;
            if (configured != null && !configured.isBlank()) {
                path = Paths.get(configured);
            } else {
                path = Paths.get("/data/schedules.csv");
                LOG.info("Using default schedules CSV at " + path);
            }
            return new FileSavedScheduleRepository(path);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Failed to initialize file-backed SavedScheduleRepository, falling back to in-memory", ex);
            return new com.csh.repository.InMemorySavedScheduleRepository();
        }
    }

    private CatalogRepository buildCatalogRepository(ServletContext ctx) {
        String configured = ctx.getInitParameter("courseCatalogFile");
        Path path;
        if (configured != null && !configured.isBlank()) {
            path = Paths.get(configured);
        } else {
            path = Paths.get("/data/courses.csv");
            LOG.info("Using default courses CSV at " + path);
        }
        try {
            if (!java.nio.file.Files.exists(path)) {
                LOG.warning("courses.csv not found at " + path + ", starting with empty catalog");
                return new InMemoryCatalogRepository(Collections.emptyList());
            }
            return new FileCatalogRepository(path);
        } catch (Exception ex) {
            LOG.log(Level.SEVERE, "Failed to initialize catalog repository, falling back to in-memory", ex);
            return new InMemoryCatalogRepository(Collections.emptyList());
        }
    }

    /**
     * Cleans up resources when the servlet context is destroyed.
     *
     * @param sce the servlet context event
     */
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // no-op
    }
}
