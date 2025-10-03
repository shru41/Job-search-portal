package com.jobapplication.util;

import org.slf4j.Logger;

import com.jobapplication.dto.ApplicationDTO;
import com.jobapplication.entity.Application;

public class ApplicationMapper {

    public static ApplicationDTO toDTO(Application app) {
        if (app == null) return null;

        ApplicationDTO dto = new ApplicationDTO();
        dto.setApplicationId(app.getApplicationId());
        dto.setJobId(app.getJobId());
        dto.setJobSeekerId(app.getJobSeekerId());
        dto.setStatus(app.getStatus());
        dto.setAppliedDate(app.getAppliedDate());
        dto.setEmployerId(app.getEmployerId());
        dto.setJobSeekerEmail(app.getJobSeekerEmail()); // ✅ NEW

        return dto;
    }

    public static Application toEntity(ApplicationDTO dto) {
        if (dto == null) return null;

        Application app = new Application();
        app.setApplicationId(dto.getApplicationId());
        app.setJobId(dto.getJobId());
        app.setJobSeekerId(dto.getJobSeekerId());
        app.setStatus(dto.getStatus());
        app.setAppliedDate(dto.getAppliedDate());
        app.setEmployerId(dto.getEmployerId());
        app.setJobSeekerEmail(dto.getJobSeekerEmail()); // ✅ NEW

        return app;
    }
}