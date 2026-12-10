
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.Status;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateResultRequest {

    @NotBlank
    private String marks;

    @NotBlank
    private String grade;

    private Status status;
}
