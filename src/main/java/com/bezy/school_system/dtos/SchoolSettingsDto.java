
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.SchoolTerm;
import lombok.Data;

import java.util.List;

@Data
public class SchoolSettingsDto {

    private Long id;

    private String schoolName;
    private String address;
    private String phone;
    private String email;
    private String website;
    private String logoUrl;

    private String academicYear;
    private SchoolTerm currentTerm;

    private List<GradeBoundaryDto> gradeBoundaries;
}
