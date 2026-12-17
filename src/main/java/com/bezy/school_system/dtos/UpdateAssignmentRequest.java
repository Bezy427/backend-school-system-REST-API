
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UpdateAssignmentRequest {

    @NotNull
    private Long id;

    @NotNull
    private Long subjectId;

    @NotNull
    private Long teacherId;

    @NotNull
    private LocalDateTime dueDate;

    @NotBlank
    @Size(max = 255)
    private String actions;

    @NotBlank
    private String academicYear;
}
