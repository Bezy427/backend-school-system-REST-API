
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.AttendanceDto;
import com.bezy.school_system.entities.Attendance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AttendanceMapper {

    @Mapping(source = "student.id", target = "studentId")
    @Mapping(
            expression = "java(attendance.getStudent().getFirstName() + \" \" + attendance.getStudent().getLastName())",
            target = "studentName"
    )
    @Mapping(source = "student.registrationNumber", target = "registrationNumber")
    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "subject.subjectName", target = "subjectName")
    AttendanceDto toDto(Attendance attendance);
}
