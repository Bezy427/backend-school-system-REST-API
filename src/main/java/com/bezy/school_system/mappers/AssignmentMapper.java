
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.AssignmentDto;
import com.bezy.school_system.entities.Assignment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AssignmentMapper {

    @Mapping(target = "subjectId", source = "subject.id")
    @Mapping(target = "subjectName", source = "subject.subjectName")
    @Mapping(target = "teacherId", source = "teacher.id")
    @Mapping(
            target = "teacherName",
            expression = "java(assignment.getTeacher().getFirstName() + \" \" + assignment.getTeacher().getLastName())"
    )
    @Mapping(target = "academicYear", source = "academicYear")
    AssignmentDto toDto(Assignment assignment);
}
