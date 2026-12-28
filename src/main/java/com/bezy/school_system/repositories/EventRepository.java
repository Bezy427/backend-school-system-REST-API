
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Event;
import com.bezy.school_system.entities.EventStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByOrderByStartDateTimeAsc();

    List<Event> findByStatusOrderByStartDateTimeAsc(EventStatus status);
}
