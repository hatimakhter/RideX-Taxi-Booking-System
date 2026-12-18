package com.akhterhunt.dto;

import java.nio.charset.StandardCharsets;

import com.akhterhunt.enums.Role;

import jakarta.validation.constraints.*;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterDTO {

    // Full Name

    @NotBlank(message = "Name is required")
    @Size(
        max = 100,
        message = "Name cannot exceed 100 characters"
    )
    private String name;


    // Email Address

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(
        max = 254,
        message = "Email cannot exceed 254 characters"
    )
    private String email;


    // Phone Number

    @NotBlank(message = "Phone number is required")
    @Pattern(
        regexp = "^[6-9][0-9]{9}$",
        message = "Enter a valid 10-digit Indian mobile number"
    )
    private String phone;


    // Password

    @NotBlank(message = "Password is required")
    @Size(
        min = 8,
        max = 64,
        message = "Password must contain 8 to 64 characters"
    )
    private String password;


    // Registration Role

    @NotNull(message = "Select a role")
    private Role role;


    // Validate Registration Role

    @AssertTrue(
        message = "Only Customer and Driver registration is allowed"
    )
    public boolean isValidRole() {

        return role == null ||
               role == Role.CUSTOMER ||
               role == Role.DRIVER;
    }


    // Validate BCrypt Password Limit

    @AssertTrue(
        message = "Password cannot exceed 72 bytes"
    )
    public boolean isPasswordWithinByteLimit() {

        return password == null ||
               password.getBytes(
                   StandardCharsets.UTF_8
               ).length <= 72;
    }
}