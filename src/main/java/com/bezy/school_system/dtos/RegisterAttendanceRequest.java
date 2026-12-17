
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class RegisterAttendanceRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Subject ID is required")
    private Long subjectId;

    @NotNull(message = "Attendance date is required")
    private LocalDate date;

    @NotBlank(message = "Attendance status is required")
    private String status;

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "\\d{4}", message = "Academic year must be a four-digit year")
    private String academicYear;
}
