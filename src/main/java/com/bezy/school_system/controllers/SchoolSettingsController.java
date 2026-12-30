
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.SchoolSettingsDto;
import com.bezy.school_system.dtos.UpdateSchoolSettingsRequest;
import com.bezy.school_system.services.SchoolSettingsService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/system-settings")
public class SchoolSettingsController {

    private final SchoolSettingsService schoolSettingsService;

    public SchoolSettingsController(
            SchoolSettingsService schoolSettingsService
    ) {
        this.schoolSettingsService = schoolSettingsService;
    }

    // GET CURRENT SCHOOL SETTINGS
    @GetMapping
    public ResponseEntity<SchoolSettingsDto> getSettings() {

        return ResponseEntity.ok(
                schoolSettingsService.getSettings()
        );
    }

    // CREATE OR UPDATE SCHOOL SETTINGS
    @PutMapping
    public ResponseEntity<SchoolSettingsDto> saveSettings(
            @Valid @RequestBody UpdateSchoolSettingsRequest request
    ) {

        return ResponseEntity.ok(
                schoolSettingsService.saveSettings(request)
        );
    }
}
