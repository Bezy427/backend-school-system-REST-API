package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.AnnouncementDto;
import com.bezy.school_system.entities.Announcement;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AnnouncementMapper {

    AnnouncementDto toDto(Announcement announcement);

    Announcement toEntity(AnnouncementDto announcementDto);

    List<AnnouncementDto> toDtoList(List<Announcement> announcements);
}