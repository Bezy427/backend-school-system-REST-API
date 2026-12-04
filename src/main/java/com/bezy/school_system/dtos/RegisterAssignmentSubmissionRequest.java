
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterAssignmentSubmissionRequest {

    @NotNull
    private Long assignmentId;

    @Size(max = 10000)
    private String submissionText;

    private String fileUrl;
}
