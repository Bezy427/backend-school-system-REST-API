
package com.bezy.school_system.dtos;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class UpdateTeacherRequest {

    private String username;
    private String firstName;
    private String lastName;

    @Email(message = "Enter a valid email address")
    private String email;

    private String password;
    private String confirmPassword;

    private String phoneNumber;
    private String address;
    private String qualification;
    private String subject;
    private LocalDate hireDate;

    private Long departmentId;

    @AssertTrue(message = "Passwords do not match")
    public boolean isPasswordsMatching() {
        if ((password == null || password.isBlank())
                && (confirmPassword == null || confirmPassword.isBlank())) {
            return true;
        }

        return password != null
                && !password.isBlank()
                && password.equals(confirmPassword);
    }
}
