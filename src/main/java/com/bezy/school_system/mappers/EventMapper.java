
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.EventDto;
import com.bezy.school_system.dtos.UpdateEventRequest;
import com.bezy.school_system.entities.Event;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface EventMapper {

    EventDto toDto(Event event);

    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    void update(
            UpdateEventRequest request,
            @MappingTarget Event event
    );
}
