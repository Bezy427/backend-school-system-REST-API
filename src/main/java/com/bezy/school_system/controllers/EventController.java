
package com.bezy.school_system.controllers;

import com.bezy.school_system.dtos.EventDto;
import com.bezy.school_system.dtos.RegisterEventRequest;
import com.bezy.school_system.dtos.UpdateEventRequest;
import com.bezy.school_system.services.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    // CREATE EVENT
    @PostMapping
    public ResponseEntity<EventDto> createEvent(
            @Valid @RequestBody RegisterEventRequest request
    ) {
        EventDto event = eventService.createEvent(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(event);
    }

    // GET PUBLISHED EVENTS
    @GetMapping
    public ResponseEntity<List<EventDto>> getPublishedEvents() {
        return ResponseEntity.ok(
                eventService.getPublishedEvents()
        );
    }

    // GET ALL EVENTS (ADMINISTRATIVE USE)
    @GetMapping("/all")
    public ResponseEntity<List<EventDto>> getAllEvents() {
        return ResponseEntity.ok(
                eventService.getAllEvents()
        );
    }

    // GET EVENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<EventDto> getEventById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                eventService.getEventById(id)
        );
    }

    // UPDATE EVENT
    @PutMapping("/{id}")
    public ResponseEntity<EventDto> updateEvent(
            @PathVariable Long id,
            @RequestBody UpdateEventRequest request
    ) {
        return ResponseEntity.ok(
                eventService.updateEvent(id, request)
        );
    }

    // DELETE EVENT
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEvent(
            @PathVariable Long id
    ) {
        eventService.deleteEventById(id);

        return ResponseEntity.noContent().build();
    }
}
