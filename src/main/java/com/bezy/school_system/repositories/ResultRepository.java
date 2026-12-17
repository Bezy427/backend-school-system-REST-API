
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Result;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResultRepository extends JpaRepository<Result, Long> {

    List<Result> findByExam_IdOrderByStudent_FirstNameAsc(Long examId);

    Optional<Result> findByExam_IdAndStudent_Id(
            Long examId,
            Long studentId
    );

    List<Result> findByStudent_IdOrderByExam_ExamDateDesc(
            Long studentId
    );
}
