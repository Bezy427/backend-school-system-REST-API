
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.PrincipalDto;
import com.bezy.school_system.dtos.UpdatePrincipalRequest;
import com.bezy.school_system.entities.Principal;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PrincipalMapper {

    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "email", source = "user.email")
    @Mapping(target = "username", source = "user.username")
    PrincipalDto toDto(Principal principal);

    void update(
            UpdatePrincipalRequest request,
            @MappingTarget Principal principal
    );
}
