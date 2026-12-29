
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ActivityLogRepository
        extends JpaRepository<ActivityLog, Long> {

    // Retrieve all activities, newest first
    List<ActivityLog> findAllByOrderByCreatedAtDesc();

    // Retrieve activities performed by a particular user
    List<ActivityLog> findByUser_IdOrderByCreatedAtDesc(Long userId);

    // Retrieve activities involving a particular entity
    List<ActivityLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(
            String entityType,
            Long entityId
    );

    // Retrieve activities by action type
    List<ActivityLog> findByActionOrderByCreatedAtDesc(String action);
}
