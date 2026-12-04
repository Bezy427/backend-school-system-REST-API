
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.AssignmentSubmission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AssignmentSubmissionRepository
        extends JpaRepository<AssignmentSubmission, Long> {

    List<AssignmentSubmission> findByStudent_IdOrderBySubmittedAtDesc(
            Long studentId
    );

    List<AssignmentSubmission> findByAssignment_IdOrderBySubmittedAtDesc(
            Long assignmentId
    );

    Optional<AssignmentSubmission> findByAssignment_IdAndStudent_Id(
            Long assignmentId,
            Long studentId
    );

    boolean existsByAssignment_IdAndStudent_Id(
            Long assignmentId,
            Long studentId
    );

    List<AssignmentSubmission>
    findByAssignment_Teacher_User_IdOrderBySubmittedAtDesc(Long userId);

    List<AssignmentSubmission>
    findByAssignment_IdAndAssignment_Teacher_User_IdOrderBySubmittedAtDesc(
            Long assignmentId,
            Long userId
    );

    Optional<AssignmentSubmission>
    findByIdAndAssignment_Teacher_User_Id(Long id, Long userId);
}
