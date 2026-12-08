
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.Status;
import lombok.Data;

@Data
public class ResultDto {

    private Long id;

    private Long examId;

    private Long studentId;

    private String studentName;

    private String registrationNumber;

    private String marks;

    private String grade;

    private Status status;
}
