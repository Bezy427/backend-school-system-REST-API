
package com.bezy.school_system.dtos;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AttendanceDto {

    private Long id;

    private Long studentId;
    private String studentName;
    private String registrationNumber;

    private Long subjectId;
    private String subjectName;

    private LocalDate date;

    private String status;

    private String academicYear;
}
