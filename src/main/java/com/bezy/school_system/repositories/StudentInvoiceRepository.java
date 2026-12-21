
package com.bezy.school_system.repositories;

import com.bezy.school_system.entities.StudentInvoice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentInvoiceRepository
        extends JpaRepository<StudentInvoice, Long> {

    Optional<StudentInvoice> findByInvoiceNumber(String invoiceNumber);

    List<StudentInvoice> findByStudent_IdOrderByIssueDateDesc(Long studentId);

    List<StudentInvoice> findByStudent_User_IdOrderByIssueDateDesc(Long userId);

    List<StudentInvoice> findByStudent_IdAndAcademicYear(
            Long studentId,
            String academicYear
    );

    List<StudentInvoice> findByStudent_IdAndAcademicYearAndTerm(
            Long studentId,
            String academicYear,
            com.bezy.school_system.entities.SchoolTerm term
    );

    List<StudentInvoice> findByFeeStructure_Id(Long feeStructureId);

    boolean existsByStudent_IdAndFeeStructure_Id(
            Long studentId,
            Long feeStructureId
    );

    boolean existsByInvoiceNumber(String invoiceNumber);
}
