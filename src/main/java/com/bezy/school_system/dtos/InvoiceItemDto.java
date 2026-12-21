
package com.bezy.school_system.dtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvoiceItemDto {

    private Long id;
    private String name;
    private String description;
    private BigDecimal amount;
}
