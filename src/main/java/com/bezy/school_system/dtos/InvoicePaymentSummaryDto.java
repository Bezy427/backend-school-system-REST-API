
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.FeeCurrency;
import com.bezy.school_system.entities.InvoiceStatus;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvoicePaymentSummaryDto {

    private Long invoiceId;

    private String invoiceNumber;

    private String studentName;

    private String registrationNumber;

    private FeeCurrency currency;

    private BigDecimal totalAmount;

    private BigDecimal amountPaid;

    private BigDecimal balance;

    private InvoiceStatus status;
}
