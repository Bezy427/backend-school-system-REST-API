
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.PaymentMethod;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class RecordPaymentRequest {

    private Long invoiceId;

    private BigDecimal amount;

    private PaymentMethod paymentMethod;

    private LocalDate paymentDate;

    private String paymentReference;

    private String description;
}
