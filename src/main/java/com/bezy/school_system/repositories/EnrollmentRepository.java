
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Enrollment;
import com.bezy.school_system.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndSubject_Id(Long studentId, Long subjectId);

    boolean existsByStudent_IdAndSubject_IdAndAcademicYear(
            Long studentId,
            Long subjectId,
            String academicYear
    );

    boolean existsByStudent_IdAndSubject_IdAndAcademicYearAndIdNot(
            Long studentId,
            Long subjectId,
            String academicYear,
            Long enrollmentId
    );

    List<Enrollment> findAllByStudent_Id(Long studentId);

    @Query("""
        SELECT DISTINCT e.student
        FROM Enrollment e
        WHERE e.subject.id = :subjectId
          AND e.academicYear = :academicYear
        ORDER BY e.student.firstName ASC, e.student.lastName ASC
        """)
    List<Student> findDistinctStudentsBySubjectIdAndAcademicYear(
            @Param("subjectId") Long subjectId,
            @Param("academicYear") String academicYear
    );

    @Query("""
        SELECT DISTINCT e.student
        FROM Enrollment e
        WHERE e.subject.id = :subjectId
        ORDER BY e.student.firstName ASC, e.student.lastName ASC
        """)
    List<Student> findDistinctStudentsBySubjectId(
            @Param("subjectId") Long subjectId
    );
}
