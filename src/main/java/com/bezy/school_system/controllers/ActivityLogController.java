package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.ActivityLogDto;
import com.bezy.school_system.services.ActivityLogService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity-logs")
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    public ActivityLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    @GetMapping
    public List<ActivityLogDto> getAllActivities() {
        return activityLogService.getAllActivities();
    }
}