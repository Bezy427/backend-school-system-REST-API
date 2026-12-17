
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.ExamDto;
import com.bezy.school_system.entities.Exam;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExamMapper {

    @Mapping(target = "studentId", ignore = true)
    @Mapping(target = "decision", ignore = true)
    @Mapping(source = "postpone", target = "postPone")
    @Mapping(source = "subject.id", target = "subjectId")
    @Mapping(source = "subject.subjectName", target = "subjectName")
    @Mapping(source = "academicYear", target = "academicYear")
    ExamDto toDto(Exam exam);
}
