package com.csh.listener;

import com.csh.model.Course;
import org.junit.jupiter.api.Test;

import javax.servlet.ServletContext;
import javax.servlet.ServletContextEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AppContextListenerTest {

    @Test
    void loadsCoursesFromSchedulesCsvWhenJsonMissing() throws Exception {
        // Create a courses.csv file with course catalog data
        Path coursesFile = Files.createTempFile("courses", ".csv");
        Files.writeString(coursesFile, String.join("\n",
                "courseCode,courseName,instructor,sectionId,days,start,end,isFull",
                "CPSC110,Computation, Programs, and Programming,Instructor A,CPSC110-A,MONDAY|WEDNESDAY,09:00,10:30,false",
                "CPSC210,Software Construction,Instructor B,CPSC210-B,MONDAY|WEDNESDAY,11:00,12:30,false"
        ));

        // Create a schedules.csv file for saved schedules
        Path schedulesFile = Files.createTempFile("schedules", ".csv");
        Files.writeString(schedulesFile, String.join("\n",
                "id,courseCodes,day,start,end,courseCode,sectionId",
                "SCH-001,\"CPSC110|CPSC210\",MONDAY,09:00,10:30,CPSC110,CPSC110-A",
                "SCH-001,\"CPSC110|CPSC210\",MONDAY,11:00,12:30,CPSC210,CPSC210-B"
        ));

        ServletContext ctx = mock(ServletContext.class);
        when(ctx.getInitParameter("courseCatalogFile")).thenReturn(coursesFile.toString());
        when(ctx.getInitParameter("savedScheduleFile")).thenReturn(schedulesFile.toString());
        Map<String, Object> attrs = new HashMap<>();
        doAnswer(invocation -> {
            attrs.put(invocation.getArgument(0), invocation.getArgument(1));
            return null;
        }).when(ctx).setAttribute(anyString(), any());
        when(ctx.getAttribute(anyString())).thenAnswer(invocation -> attrs.get(invocation.getArgument(0)));

        AppContextListener listener = new AppContextListener();
        listener.contextInitialized(new ServletContextEvent(ctx));

        @SuppressWarnings("unchecked")
        List<Course> courses = ((com.csh.service.CatalogService) ctx.getAttribute(AppContextListener.ATTR_CATALOG)).getCourses();
        assertEquals(2, courses.size());
    }
}
