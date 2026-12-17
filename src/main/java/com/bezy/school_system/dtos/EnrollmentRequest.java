
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EnrollmentRequest {

    @NotNull(message = "Student is required.")
    private Long studentId;

    @NotNull(message = "Subject is required.")
    private Long subjectId;

    @NotBlank(message = "Academic year is required.")
    private String academicYear;

    @NotBlank(message = "Grade or form is required.")
    private String form;

    private LocalDate dateIssued;

    private String prevResults;

    private String prevSchool;
}
