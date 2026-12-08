
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    // Student assignments
    List<Assignment> findDistinctBySubject_Enrollments_Student_IdOrderByDueDateAsc(
            Long studentId
    );

    boolean existsByIdAndSubject_Enrollments_Student_Id(
            Long assignmentId,
            Long studentId
    );

    // Teacher assignments
    List<Assignment> findByTeacher_User_IdOrderByDueDateAsc(Long userId);

    Optional<Assignment> findByIdAndTeacher_User_Id(
            Long assignmentId,
            Long userId
    );

    // Subjects already assigned to a teacher
    @Query("""
        SELECT DISTINCT a.subject.subjectName
        FROM Assignment a
        WHERE a.teacher.user.id = :userId
        ORDER BY a.subject.subjectName
        """)
    List<String> findDistinctSubjectsByTeacherUserId(
            @Param("userId") Long userId
    );
}
