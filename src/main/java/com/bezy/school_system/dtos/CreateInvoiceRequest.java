
package com.bezy.school_system.dtos;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateInvoiceRequest {

    private Long studentId;
    private Long feeStructureId;
    private LocalDate dueDate;
}
