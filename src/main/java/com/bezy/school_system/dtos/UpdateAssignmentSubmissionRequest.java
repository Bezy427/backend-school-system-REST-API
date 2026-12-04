
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateAssignmentSubmissionRequest {

    @Size(max = 10000)
    private String submissionText;

    private String fileUrl;
}
