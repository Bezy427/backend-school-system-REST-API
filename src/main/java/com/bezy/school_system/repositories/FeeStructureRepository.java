
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.FeeCurrency;
import com.bezy.school_system.entities.FeeStructure;
import com.bezy.school_system.entities.SchoolTerm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeeStructureRepository
        extends JpaRepository<FeeStructure, Long> {

    List<FeeStructure> findByAcademicYear(String academicYear);

    List<FeeStructure> findByGrade(String grade);

    List<FeeStructure> findByAcademicYearAndGrade(
            String academicYear,
            String grade
    );

    List<FeeStructure> findByAcademicYearAndTerm(
            String academicYear,
            SchoolTerm term
    );

    Optional<FeeStructure> findByGradeAndAcademicYearAndTermAndCurrency(
            String grade,
            String academicYear,
            SchoolTerm term,
            FeeCurrency currency
    );

    boolean existsByGradeAndAcademicYearAndTermAndCurrency(
            String grade,
            String academicYear,
            SchoolTerm term,
            FeeCurrency currency
    );

    List<FeeStructure> findByActiveTrue();

    List<FeeStructure> findByGradeAndActiveTrue(String grade);
}
