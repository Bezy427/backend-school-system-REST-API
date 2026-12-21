
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.FeeCurrency;
import com.bezy.school_system.entities.SchoolTerm;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class FeeStructureDto {

    private Long id;
    private String grade;
    private String academicYear;
    private SchoolTerm term;
    private FeeCurrency currency;
    private String description;
    private boolean active;
    private List<FeeItemDto> feeItems;
    private BigDecimal totalAmount;
}
