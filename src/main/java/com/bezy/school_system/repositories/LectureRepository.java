package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Lecture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LectureRepository extends JpaRepository<Lecture, Long> {

    @Query("""
        SELECT DISTINCT l
        FROM Lecture l
        WHERE LOWER(l.subjectName) IN (
            SELECT LOWER(e.subject.subjectName)
            FROM Enrollment e
            WHERE e.student.id = :studentId
        )
        """)
    List<Lecture> findLecturesForStudent(@Param("studentId") Long studentId);
}