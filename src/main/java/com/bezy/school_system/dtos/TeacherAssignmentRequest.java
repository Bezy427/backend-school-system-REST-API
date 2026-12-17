
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record TeacherAssignmentRequest(
        @NotNull Long subjectId,
        @NotNull LocalDateTime dueDate,
        @NotBlank @Size(max = 255) String actions,
        @NotBlank String academicYear
) {
}
