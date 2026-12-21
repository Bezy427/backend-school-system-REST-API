
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.FeeCurrency;
import com.bezy.school_system.entities.PaymentMethod;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ReceiptDto {

    private Long id;
    private String receiptNumber;

    private Long paymentId;
    private String paymentReference;

    private Long invoiceId;
    private String invoiceNumber;

    private Long studentId;
    private String studentName;
    private String registrationNumber;
    private String grade;

    private String academicYear;
    private String term;

    private BigDecimal amount;
    private FeeCurrency currency;
    private PaymentMethod paymentMethod;
    private LocalDate paymentDate;

    private BigDecimal previousBalance;
    private BigDecimal remainingBalance;

    private LocalDateTime issuedAt;
    private String receivedBy;
    private String description;
}
