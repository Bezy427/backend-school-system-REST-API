
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.AnnouncementDto;
import com.bezy.school_system.dtos.RegisterAnnouncementRequest;
import com.bezy.school_system.dtos.UpdateAnnouncementRequest;
import com.bezy.school_system.entities.Announcement;
import com.bezy.school_system.entities.AnnouncementStatus;
import com.bezy.school_system.mappers.AnnouncementMapper;
import com.bezy.school_system.repositories.AnnouncementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AnnouncementService {

    private final AnnouncementRepository announcementRepository;
    private final AnnouncementMapper announcementMapper;
    private final ActivityLogService activityLogService;

    public AnnouncementDto createAnnouncement(
            RegisterAnnouncementRequest request
    ) {
        Announcement announcement = new Announcement();

        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setStatus(request.getStatus());

        if (request.getStatus() == AnnouncementStatus.PUBLISHED) {
            announcement.setPublishedAt(LocalDateTime.now());
        }

        Announcement saved = announcementRepository.save(announcement);

        activityLogService.logActivity(
                "CREATE",
                "ANNOUNCEMENT",
                saved.getId(),
                "Created announcement: " + saved.getTitle()
        );

        return announcementMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> getAllAnnouncements() {
        return announcementMapper.toDtoList(
                announcementRepository.findAllByOrderByCreatedAtDesc()
        );
    }

    @Transactional(readOnly = true)
    public List<AnnouncementDto> getPublishedAnnouncements() {
        return announcementMapper.toDtoList(
                announcementRepository.findByStatusOrderByPublishedAtDesc(
                        AnnouncementStatus.PUBLISHED
                )
        );
    }

    @Transactional(readOnly = true)
    public AnnouncementDto getAnnouncementById(Long id) {
        return announcementMapper.toDto(findAnnouncement(id));
    }

    public AnnouncementDto updateAnnouncement(
            Long id,
            UpdateAnnouncementRequest request
    ) {
        Announcement announcement = findAnnouncement(id);

        boolean wasPublished =
                announcement.getStatus() == AnnouncementStatus.PUBLISHED;

        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setStatus(request.getStatus());

        if (request.getStatus() == AnnouncementStatus.PUBLISHED) {
            if (!wasPublished || announcement.getPublishedAt() == null) {
                announcement.setPublishedAt(LocalDateTime.now());
            }
        } else {
            announcement.setPublishedAt(null);
        }

        Announcement updated = announcementRepository.save(announcement);

        activityLogService.logActivity(
                "UPDATE",
                "ANNOUNCEMENT",
                updated.getId(),
                "Updated announcement: " + updated.getTitle()
        );

        return announcementMapper.toDto(updated);
    }

    public void deleteAnnouncement(Long id) {
        Announcement announcement = findAnnouncement(id);

        activityLogService.logActivity(
                "DELETE",
                "ANNOUNCEMENT",
                announcement.getId(),
                "Deleted announcement: " + announcement.getTitle()
        );

        announcementRepository.delete(announcement);
    }

    private Announcement findAnnouncement(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Announcement not found with id: " + id
                ));
    }
}
