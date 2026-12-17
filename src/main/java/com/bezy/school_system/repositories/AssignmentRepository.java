
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    // Legacy student assignment query - retained for compatibility.
    List<Assignment> findDistinctBySubject_Enrollments_Student_IdOrderByDueDateAsc(
            Long studentId
    );

    // Legacy enrollment check - retained for existing service dependencies.
    boolean existsByIdAndSubject_Enrollments_Student_Id(
            Long assignmentId,
            Long studentId
    );

    // Student assignments must match both subject and academic year.
    @Query("""
        SELECT DISTINCT a
        FROM Assignment a
        WHERE EXISTS (
            SELECT e.id
            FROM Enrollment e
            WHERE e.student.id = :studentId
              AND e.subject.id = a.subject.id
              AND e.academicYear = a.academicYear
        )
        ORDER BY a.dueDate ASC
        """)
    List<Assignment> findAssignmentsForStudentByEnrollment(
            @Param("studentId") Long studentId
    );

    // Verify that a student is enrolled in the assignment's subject
    // for the exact academic year of that assignment.
    @Query("""
        SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END
        FROM Assignment a
        WHERE a.id = :assignmentId
          AND EXISTS (
              SELECT e.id
              FROM Enrollment e
              WHERE e.student.id = :studentId
                AND e.subject.id = a.subject.id
                AND e.academicYear = a.academicYear
          )
        """)
    boolean existsForStudentAndAcademicYear(
            @Param("assignmentId") Long assignmentId,
            @Param("studentId") Long studentId
    );

    // Teacher assignments.
    List<Assignment> findByTeacher_User_IdOrderByDueDateAsc(Long userId);

    Optional<Assignment> findByIdAndTeacher_User_Id(
            Long assignmentId,
            Long userId
    );

    // Subjects already represented by a teacher's assignments.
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
