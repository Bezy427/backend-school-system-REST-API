
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // All attendance records for a student
    List<Attendance> findByStudent_IdOrderByDateDesc(Long studentId);

    // Student attendance filtered by academic year
    List<Attendance> findByStudent_IdAndAcademicYearOrderByDateDesc(
            Long studentId,
            String academicYear
    );

    // Attendance for a subject and academic year
    List<Attendance> findBySubject_IdAndAcademicYearOrderByDateDesc(
            Long subjectId,
            String academicYear
    );

    // Attendance for a particular student and subject
    List<Attendance> findByStudent_IdAndSubject_IdOrderByDateDesc(
            Long studentId,
            Long subjectId
    );

    // Attendance for a student, subject and academic year
    List<Attendance> findByStudent_IdAndSubject_IdAndAcademicYearOrderByDateDesc(
            Long studentId,
            Long subjectId,
            String academicYear
    );

    // Check whether attendance already exists for this student, subject and date
    boolean existsByStudent_IdAndSubject_IdAndDateAndAcademicYear(
            Long studentId,
            Long subjectId,
            LocalDate date,
            String academicYear
    );

    // Find a particular attendance record
    Optional<Attendance> findByStudent_IdAndSubject_IdAndDateAndAcademicYear(
            Long studentId,
            Long subjectId,
            LocalDate date,
            String academicYear
    );

    // Attendance records for a specific subject, date and academic year
    List<Attendance> findBySubject_IdAndDateAndAcademicYear(
            Long subjectId,
            LocalDate date,
            String academicYear
    );
}
