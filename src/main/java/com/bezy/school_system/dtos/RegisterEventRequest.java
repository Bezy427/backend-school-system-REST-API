
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.EventCategory;
import com.bezy.school_system.entities.EventStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class RegisterEventRequest {

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private EventCategory category;

    @NotNull
    private LocalDateTime startDateTime;

    @NotNull
    private LocalDateTime endDateTime;

    private String venue;

    private String organizer;

    private EventStatus status;
}
