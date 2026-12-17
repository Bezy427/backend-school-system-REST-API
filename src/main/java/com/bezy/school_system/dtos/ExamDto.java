
package com.bezy.school_system.dtos;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ExamDto {

    private Long id;

    private Long studentId;

    private Long subjectId;

    private String subjectName;

    private String academicYear;

    private LocalDate examDate;

    private String decision;

    private LocalTime startTime;

    private LocalTime endTime;

    private String postPone;
}
