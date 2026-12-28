
package com.bezy.school_system.services;

import com.bezy.school_system.dtos.EventDto;
import com.bezy.school_system.dtos.RegisterEventRequest;
import com.bezy.school_system.dtos.UpdateEventRequest;
import com.bezy.school_system.entities.Event;
import com.bezy.school_system.entities.EventStatus;
import com.bezy.school_system.mappers.EventMapper;
import com.bezy.school_system.repositories.EventRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class EventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    public EventService(
            EventRepository eventRepository,
            EventMapper eventMapper
    ) {
        this.eventRepository = eventRepository;
        this.eventMapper = eventMapper;
    }

    public EventDto createEvent(RegisterEventRequest request) {

        validateEventDates(
                request.getStartDateTime(),
                request.getEndDateTime()
        );

        Event event = new Event();

        event.setTitle(request.getTitle());
        event.setDescription(request.getDescription());
        event.setCategory(request.getCategory());
        event.setStartDateTime(request.getStartDateTime());
        event.setEndDateTime(request.getEndDateTime());
        event.setVenue(request.getVenue());
        event.setOrganizer(request.getOrganizer());

        event.setStatus(
                request.getStatus() != null
                        ? request.getStatus()
                        : EventStatus.DRAFT
        );

        Event savedEvent = eventRepository.save(event);

        return eventMapper.toDto(savedEvent);
    }

    public EventDto updateEvent(
            Long id,
            UpdateEventRequest request
    ) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Event not found"
                        )
                );

        eventMapper.update(request, event);

        validateEventDates(
                event.getStartDateTime(),
                event.getEndDateTime()
        );

        Event updatedEvent = eventRepository.save(event);

        return eventMapper.toDto(updatedEvent);
    }

    @Transactional(readOnly = true)
    public List<EventDto> getAllEvents() {

        return eventRepository.findAllByOrderByStartDateTimeAsc()
                .stream()
                .map(eventMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EventDto> getPublishedEvents() {

        return eventRepository
                .findByStatusOrderByStartDateTimeAsc(
                        EventStatus.PUBLISHED
                )
                .stream()
                .map(eventMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public EventDto getEventById(Long id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Event not found"
                        )
                );

        return eventMapper.toDto(event);
    }

    public void deleteEventById(Long id) {

        Event event = eventRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Event not found"
                        )
                );

        eventRepository.delete(event);
    }

    private void validateEventDates(
            java.time.LocalDateTime startDateTime,
            java.time.LocalDateTime endDateTime
    ) {
        if (startDateTime == null || endDateTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Event start and end date/time are required"
            );
        }

        if (!endDateTime.isAfter(startDateTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Event end date/time must be after its start date/time"
            );
        }
    }
}
