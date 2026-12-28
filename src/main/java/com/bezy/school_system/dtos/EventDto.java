
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.EventCategory;
import com.bezy.school_system.entities.EventStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EventDto {

    private Long id;

    private String title;

    private String description;

    private EventCategory category;

    private LocalDateTime startDateTime;

    private LocalDateTime endDateTime;

    private String venue;

    private String organizer;

    private EventStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
