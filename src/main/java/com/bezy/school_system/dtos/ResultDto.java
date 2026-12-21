
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.Status;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class ResultDto {

    private Long id;

    private Long examId;

    private Long studentId;

    private String studentName;

    private String registrationNumber;

    private String subjectName;

    private String academicYear;

    private LocalDate examDate;

    private LocalTime startTime;

    private LocalTime endTime;

    private String postpone;

    private String marks;

    private String grade;

    private Status status;
}
