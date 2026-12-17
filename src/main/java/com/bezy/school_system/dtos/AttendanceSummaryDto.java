
package com.bezy.school_system.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSummaryDto {

    private Long studentId;
    private String studentName;
    private String registrationNumber;

    private Long subjectId;
    private String subjectName;

    private String academicYear;

    private long totalRecords;
    private long presentCount;
    private long absentCount;
    private long lateCount;
    private long excusedCount;

    private double attendancePercentage;
}
