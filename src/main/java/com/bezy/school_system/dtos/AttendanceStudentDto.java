
package com.bezy.school_system.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceStudentDto {

    private Long studentId;
    private String studentName;
    private String registrationNumber;
}
