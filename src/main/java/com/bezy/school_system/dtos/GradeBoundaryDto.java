
package com.bezy.school_system.dtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GradeBoundaryDto {

    private Long id;
    private BigDecimal minimumMark;
    private BigDecimal maximumMark;
    private String grade;
    private String description;
}
