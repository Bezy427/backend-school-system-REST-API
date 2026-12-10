
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record TeacherAssignmentRequest(
        @NotNull Long subjectId,
        @NotNull LocalDateTime dueDate,
        @NotBlank String actions
) {
}
