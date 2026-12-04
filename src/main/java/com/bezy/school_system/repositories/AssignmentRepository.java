package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findDistinctBySubject_Enrollments_Student_IdOrderByDueDateAsc(
            Long studentId
    );

    boolean existsByIdAndSubject_Enrollments_Student_Id(
            Long assignmentId,
            Long studentId
    );
}