
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.PostPone;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateExamRequest {

    @NotNull
    private Long subjectId;

    @NotNull
    private LocalDate examDate;

    @NotNull
    private LocalTime startTime;

    @NotNull
    private LocalTime endTime;

    @NotNull
    private PostPone postpone;
}
