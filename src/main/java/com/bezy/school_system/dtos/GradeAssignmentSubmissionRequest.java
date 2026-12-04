
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GradeAssignmentSubmissionRequest {

    @NotNull
    @DecimalMin(
            value = "0.0",
            message = "Marks cannot be negative"
    )
    private Double marks;

    @Size(max = 10000)
    private String teacherFeedback;
}
