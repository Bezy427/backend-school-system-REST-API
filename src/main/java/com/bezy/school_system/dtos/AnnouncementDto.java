
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.AnnouncementStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementDto {

    private Long id;

    private String title;

    private String content;

    private AnnouncementStatus status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private LocalDateTime publishedAt;
}
