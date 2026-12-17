
package com.bezy.school_system.dtos;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EnrollmentDto {

    private Long id;

    private LocalDate dateIssued;

    private Long studentId;

    private String studentFirstName;

    private String studentLastName;

    private String registrationNumber;

    private Long subjectId;

    private String subjectName;

    private String academicYear;

    private String form;

    private String prevResults;

    private String prevSchool;
}
