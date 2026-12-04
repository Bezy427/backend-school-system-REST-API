
package com.bezy.school_system.mappers;

import com.bezy.school_system.dtos.AssignmentSubmissionDto;
import com.bezy.school_system.entities.AssignmentSubmission;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AssignmentSubmissionMapper {

    @Mapping(target = "assignmentId", source = "assignment.id")
    @Mapping(target = "subjectName", source = "assignment.subject.subjectName")
    @Mapping(target = "assignmentActions", source = "assignment.actions")
    @Mapping(target = "dueDate", source = "assignment.dueDate")
    @Mapping(target = "studentId", source = "student.id")
    @Mapping(
            target = "studentName",
            expression = "java(submission.getStudent().getFirstName() + \" \" + submission.getStudent().getLastName())"
    )
    AssignmentSubmissionDto toDto(AssignmentSubmission submission);
}
