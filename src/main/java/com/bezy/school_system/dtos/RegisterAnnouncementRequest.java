package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.AnnouncementStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterAnnouncementRequest {

    @NotBlank(message = "Announcement title is required")
    @Size(max = 200, message = "Title cannot exceed 200 characters")
    private String title;

    @NotBlank(message = "Announcement content is required")
    private String content;

    @NotNull(message = "Announcement status is required")
    private AnnouncementStatus status;
}