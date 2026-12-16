
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.StudentDto;
import com.bezy.school_system.dtos.UpdateStudentRequest;
import com.bezy.school_system.entities.Student;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.accountStatus", target = "accountStatus")
    StudentDto toDto(Student student);

    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    @Mapping(source = "phone", target = "parentContact")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "role", ignore = true)
    void update(
            UpdateStudentRequest request,
            @MappingTarget Student student
    );
}
