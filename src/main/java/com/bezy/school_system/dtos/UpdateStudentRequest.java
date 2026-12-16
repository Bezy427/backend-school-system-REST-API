
package com.bezy.school_system.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStudentRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String password;
    private String phone;
    private String username;
    private String grade;
    private String registrationNumber;
    private LocalDate dateOfBirth;
    private String gender;
}
