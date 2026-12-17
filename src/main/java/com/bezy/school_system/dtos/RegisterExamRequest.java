
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.PostPone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class RegisterExamRequest {

    private Long id;

    private String subjectName;

    @NotNull(message = "Exam date is required.")
    private LocalDate examDate;

    @NotNull(message = "Exam start time is required.")
    private LocalTime startTime;

    @NotNull(message = "Exam end time is required.")
    private LocalTime endTime;

    @NotNull(message = "Postpone decision is required.")
    private PostPone postPone;

    @NotBlank(message = "Academic year is required.")
    private String academicYear;
}
