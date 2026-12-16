
package com.bezy.school_system.dtos;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PrincipalDto {

    private Long id;
    private String officeLocation;
    private LocalDate startDate;

    private String firstName;
    private String lastName;
    private String email;
    private String username;
}
