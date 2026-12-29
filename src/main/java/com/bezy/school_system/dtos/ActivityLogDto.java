package com.bezy.school_system.dtos;

import java.time.LocalDateTime;

public record ActivityLogDto(
        Long id,
        Long userId,
        String userName,
        String role,
        String action,
        String entityType,
        Long entityId,
        String description,
        LocalDateTime createdAt
) {
}