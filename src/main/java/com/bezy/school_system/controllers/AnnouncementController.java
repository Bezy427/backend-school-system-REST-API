
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.AnnouncementDto;
import com.bezy.school_system.dtos.RegisterAnnouncementRequest;
import com.bezy.school_system.dtos.UpdateAnnouncementRequest;
import com.bezy.school_system.services.AnnouncementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    // Principal: Create announcement
    @PostMapping
    public ResponseEntity<AnnouncementDto> createAnnouncement(
            @Valid @RequestBody RegisterAnnouncementRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(announcementService.createAnnouncement(request));
    }

    // Principal: Get all announcements
    @GetMapping("/all")
    public ResponseEntity<List<AnnouncementDto>> getAllAnnouncements() {
        return ResponseEntity.ok(
                announcementService.getAllAnnouncements()
        );
    }

    // Students, teachers and principal: Get published announcements
    @GetMapping
    public ResponseEntity<List<AnnouncementDto>> getPublishedAnnouncements() {
        return ResponseEntity.ok(
                announcementService.getPublishedAnnouncements()
        );
    }

    // Principal: Get announcement by ID
    @GetMapping("/{id}")
    public ResponseEntity<AnnouncementDto> getAnnouncementById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                announcementService.getAnnouncementById(id)
        );
    }

    // Principal: Update announcement
    @PutMapping("/{id}")
    public ResponseEntity<AnnouncementDto> updateAnnouncement(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAnnouncementRequest request
    ) {
        return ResponseEntity.ok(
                announcementService.updateAnnouncement(id, request)
        );
    }

    // Principal: Delete announcement
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAnnouncement(
            @PathVariable Long id
    ) {
        announcementService.deleteAnnouncement(id);

        return ResponseEntity.noContent().build();
    }
}
