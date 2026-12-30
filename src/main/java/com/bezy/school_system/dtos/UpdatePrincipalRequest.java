
package com.bezy.school_system.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UpdatePrincipalRequest {

    private String firstName;
    private String lastName;
    private String email;
    private String username;

    // Required only when changing password
    private String currentPassword;
    private String password;
    private String confirmPassword;
}
