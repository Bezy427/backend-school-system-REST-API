package com.bezy.school_system.services;

import com.bezy.school_system.dtos.ActivityLogDto;
import com.bezy.school_system.entities.ActivityLog;
import com.bezy.school_system.entities.User;
import com.bezy.school_system.repositories.ActivityLogRepository;
import com.bezy.school_system.repositories.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final UserRepository userRepository;

    public ActivityLogService(
            ActivityLogRepository activityLogRepository,
            UserRepository userRepository
    ) {
        this.activityLogRepository = activityLogRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void logActivity(
            String action,
            String entityType,
            Long entityId,
            String description
    ) {

        ActivityLog activityLog = new ActivityLog();

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && !"anonymousUser".equals(authentication.getName())) {

            User user = userRepository
                    .findByEmail(authentication.getName())
                    .orElse(null);

            activityLog.setUser(user);
        }

        activityLog.setAction(action);
        activityLog.setEntityType(entityType);
        activityLog.setEntityId(entityId);
        activityLog.setDescription(description);

        activityLogRepository.save(activityLog);
    }

    @Transactional(readOnly = true)
    public List<ActivityLogDto> getAllActivities() {

        return activityLogRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    private ActivityLogDto convertToDto(ActivityLog activityLog) {

        User user = activityLog.getUser();

        String userName = "System";
        String role = "SYSTEM";
        Long userId = null;

        if (user != null) {

            userId = user.getId();
            role = user.getRole() != null
                    ? user.getRole().name()
                    : "UNKNOWN";

            String firstName = user.getFirstName() != null
                    ? user.getFirstName()
                    : "";

            String lastName = user.getLastName() != null
                    ? user.getLastName()
                    : "";

            userName = (firstName + " " + lastName).trim();

            if (userName.isBlank()) {
                userName = user.getUsername();
            }
        }

        return new ActivityLogDto(
                activityLog.getId(),
                userId,
                userName,
                role,
                activityLog.getAction(),
                activityLog.getEntityType(),
                activityLog.getEntityId(),
                activityLog.getDescription(),
                activityLog.getCreatedAt()
        );
    }
}