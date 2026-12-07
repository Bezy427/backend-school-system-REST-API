
package com.bezy.school_system.dtos;

import java.time.LocalDate;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TeacherDto {

    private Long id;
    private Long userId;

    private String username;
    private String firstName;
    private String lastName;
    private String email;

    private String subject;
    private String qualification;
    private LocalDate hireDate;
    private String phoneNumber;

    private String role;
    private String address;

    private Long departmentId;
    private String departmentName;
}
