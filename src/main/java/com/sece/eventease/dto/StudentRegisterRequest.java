package com.sece.eventease.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class StudentRegisterRequest {
    @NotBlank(message = "Student name is required")
    private String name;

    @NotBlank(message = "Register number is required")
    @Pattern(regexp = "^\\d{12}$", message = "Sri Eshwar College register numbers must be exactly 12 digits")
    private String registerNumber;

    @NotBlank(message = "Institutional email is required")
    @Email(message = "Valid institutional email is required")
    private String email;

    @NotBlank(message = "Department is required")
    private String department;

    private String year;
    private String phone;
    private String password;
}
