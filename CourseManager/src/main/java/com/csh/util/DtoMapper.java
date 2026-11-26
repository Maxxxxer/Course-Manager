package com.csh.util;

import com.csh.dto.*;
import com.csh.model.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Utility class for mapping between model objects and DTOs.
 * Provides static methods to convert domain models to data transfer objects
 * for client-server communication.
 */
public class DtoMapper {
    private DtoMapper() {}

    /**
     * Converts a Course model to a CourseDTO.
     *
     * @param course the course to convert
     * @return the corresponding DTO, or null if input is null
     */
    public static CourseDTO toDto(Course course) {
        if (course == null) return null;
        CourseDTO dto = new CourseDTO();
        dto.code = course.getCode();
        dto.name = course.getName();
        dto.instructor = course.getInstructor();
        dto.sections = course.getSections().stream()
                .map(DtoMapper::toDto)
                .collect(Collectors.toList());
        return dto;
    }

    /**
     * Converts a list of Course models to CourseDTOs.
     *
     * @param courses the list of courses to convert
     * @return the list of corresponding DTOs
     */
    public static List<CourseDTO> toDtoCourses(List<Course> courses) {
        return courses.stream().map(DtoMapper::toDto).collect(Collectors.toList());
    }

    /**
     * Converts a Schedule model to a ScheduleDTO.
     *
     * @param schedule the schedule to convert
     * @return the corresponding DTO, or null if input is null
     */
    public static ScheduleDTO toDto(Schedule schedule) {
        if (schedule == null) return null;
        ScheduleDTO dto = new ScheduleDTO();
        dto.id = schedule.getId();
        dto.courseCodes = schedule.getCourseCodes();
        dto.blocks = schedule.getBlocks().stream()
                .map(DtoMapper::toDto)
                .collect(Collectors.toList());
        return dto;
    }

    /**
     * Converts a Section model to a SectionDTO.
     *
     * @param section the section to convert
     * @return the corresponding DTO, or null if input is null
     */
    public static SectionDTO toDto(Section section) {
        if (section == null) return null;
        SectionDTO dto = new SectionDTO();
        dto.id = section.getId();
        dto.days = section.getDays();
        dto.start = section.getStart();
        dto.end = section.getEnd();
        dto.isFull = section.isFull();
        return dto;
    }

    /**
     * Converts a ScheduledBlock model to a ScheduledBlockDTO.
     *
     * @param block the scheduled block to convert
     * @return the corresponding DTO, or null if input is null
     */
    public static ScheduledBlockDTO toDto(ScheduledBlock block) {
        if (block == null) return null;
        ScheduledBlockDTO dto = new ScheduledBlockDTO();
        dto.day = block.getDay();
        dto.start = block.getStart();
        dto.end = block.getEnd();
        dto.courseCode = block.getCourseCode();
        dto.sectionId = block.getSectionId();
        return dto;
    }
}
