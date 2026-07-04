package com.codereviewer.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    private String fullName;

    @Email(message = "Email must be valid")
    private String email;

    // Optional: only set if user wants to change password
    private String currentPassword;
    private String newPassword;
}
