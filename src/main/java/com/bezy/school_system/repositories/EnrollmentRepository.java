
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudent_IdAndSubject_Id(
            Long studentId,
            Long subjectId
    );
}
