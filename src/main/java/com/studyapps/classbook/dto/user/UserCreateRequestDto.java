package com.studyapps.classbook.dto.user;

import com.studyapps.classbook.annotation.RoleConstraint;
import com.studyapps.classbook.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserCreateRequestDto(
        @NotBlank(message = "Username is required")
        @Size(max = 255, message = "Username must be less than 255 characters")
        String username,

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 255, message = "Password must be between 8 and 255 characters")
        String password,

        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        String email,

        @RoleConstraint(allowedRoles = {"STUDENT", "PARENT"}, message = "Role must be 'STUDENT' or 'PARENT'")
        User.Role role
) {}
