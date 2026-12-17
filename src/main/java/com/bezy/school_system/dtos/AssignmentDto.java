
package com.bezy.school_system.dtos;

import java.time.LocalDateTime;

public record AssignmentDto(
        Long id,
        String actions,
        LocalDateTime dueDate,
        Long subjectId,
        String subjectName,
        Long teacherId,
        String teacherName,
        String academicYear
) {
}
