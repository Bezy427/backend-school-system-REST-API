
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.SubmissionStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class AssignmentSubmissionDto {

    private Long id;

    private Long assignmentId;
    private String subjectName;
    private String assignmentActions;
    private LocalDateTime dueDate;

    private Long studentId;
    private String studentName;

    private String submissionText;
    private String fileUrl;
    private LocalDateTime submittedAt;

    private SubmissionStatus status;

    private Double marks;
    private String teacherFeedback;
    private LocalDateTime gradedAt;
}
