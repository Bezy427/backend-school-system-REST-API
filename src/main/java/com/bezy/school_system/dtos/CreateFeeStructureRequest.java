
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.FeeCurrency;
import com.bezy.school_system.entities.SchoolTerm;
import lombok.Data;

import java.util.List;

@Data
public class CreateFeeStructureRequest {

    private String grade;
    private String academicYear;
    private SchoolTerm term;
    private FeeCurrency currency;
    private String description;
    private List<FeeItemRequest> feeItems;
}
