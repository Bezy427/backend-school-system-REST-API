
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.FeeCurrency;
import com.bezy.school_system.entities.InvoiceStatus;
import com.bezy.school_system.entities.SchoolTerm;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class StudentInvoiceDto {

    private Long id;
    private String invoiceNumber;

    private Long studentId;
    private String studentName;
    private String registrationNumber;
    private String grade;

    private Long feeStructureId;

    private String academicYear;
    private SchoolTerm term;
    private FeeCurrency currency;

    private BigDecimal totalAmount;
    private BigDecimal amountPaid;
    private BigDecimal balance;

    private InvoiceStatus status;

    private LocalDate issueDate;
    private LocalDate dueDate;

    private List<InvoiceItemDto> invoiceItems;
}
