
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.Status;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterResultRequest {

    @NotNull
    private Long examId;

    @NotNull
    private Long studentId;

    @NotBlank
    private String marks;

    @NotBlank
    private String grade;

    private Status status;
}
