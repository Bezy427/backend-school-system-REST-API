
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.EnrollmentDto;
import com.bezy.school_system.entities.Enrollment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EnrollmentMapper {

    @Mapping(source = "student.id", target = "studentId")
    @Mapping(source = "student.firstName", target = "studentFirstName")
    @Mapping(source = "student.lastName", target = "studentLastName")
    @Mapping(source = "student.registrationNumber", target = "registrationNumber")
    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "subject.subjectName", target = "subjectName")
    EnrollmentDto toDto(Enrollment enrollment);
}
