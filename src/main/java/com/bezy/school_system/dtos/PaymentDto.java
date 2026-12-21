
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.FeeCurrency;
import com.bezy.school_system.entities.PaymentMethod;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class PaymentDto {

    private Long id;

    private String paymentReference;

    private String receiptNumber;

    private Long invoiceId;

    private String invoiceNumber;

    private Long studentId;

    private String studentName;

    private String registrationNumber;

    private BigDecimal amount;

    private FeeCurrency currency;

    private PaymentMethod paymentMethod;

    private LocalDate paymentDate;

    private LocalDateTime recordedAt;

    private String description;

    private String receivedBy;
}
