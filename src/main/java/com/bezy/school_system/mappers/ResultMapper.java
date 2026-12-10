
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.ResultDto;
import com.bezy.school_system.entities.Result;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ResultMapper {

    @Mapping(source = "exam.id", target = "examId")
    @Mapping(source = "student.id", target = "studentId")
    @Mapping(
            expression = "java(result.getStudent().getFirstName() + \" \" + result.getStudent().getLastName())",
            target = "studentName"
    )
    @Mapping(source = "student.registrationNumber", target = "registrationNumber")
    ResultDto toDto(Result result);
}
