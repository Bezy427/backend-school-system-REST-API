package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Announcement;
import com.bezy.school_system.entities.AnnouncementStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    List<Announcement> findAllByOrderByCreatedAtDesc();

    List<Announcement> findByStatusOrderByPublishedAtDesc(
            AnnouncementStatus status
    );
}
