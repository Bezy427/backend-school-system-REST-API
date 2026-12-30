
package com.bezy.school_system.dtos;

import com.bezy.school_system.entities.SchoolTerm;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class UpdateSchoolSettingsRequest {

    @NotBlank(message = "School name is required.")
    @Size(max = 255)
    private String schoolName;

    @Size(max = 500)
    private String address;

    @Size(max = 50)
    private String phone;

    @Email(message = "Enter a valid school email address.")
    @Size(max = 150)
    private String email;

    @Size(max = 255)
    private String website;

    @Size(max = 1000)
    private String logoUrl;

    @NotBlank(message = "Academic year is required.")
    @Size(max = 20)
    private String academicYear;

    @NotNull(message = "Current term is required.")
    private SchoolTerm currentTerm;

    @Valid
    private List<GradeBoundaryDto> gradeBoundaries;
}
