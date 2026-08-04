package com.sample.dto;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Serdeable
public record EmployeeCreateRequest(
        @NotBlank(message = "Employee code is required")
        @Size(max = 20, message = "Employee code must not exceed 20 characters")
        String employeeCode,

        @NotBlank(message = "First name is required")
        @Size(max = 80, message = "First name must not exceed 80 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 80, message = "Last name must not exceed 80 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 120, message = "Email must not exceed 120 characters")
        String email,

        @NotBlank(message = "Mobile number is required")
        @Pattern(regexp = "^[0-9+\\-() ]{7,20}$", message = "Mobile number must contain digits and optional formatting characters")
        String mobile,

        @NotBlank(message = "Department is required")
        @Size(max = 80, message = "Department must not exceed 80 characters")
        String department,

        @NotBlank(message = "Designation is required")
        @Size(max = 80, message = "Designation must not exceed 80 characters")
        String designation,

        @NotNull(message = "Salary is required")
        @Positive(message = "Salary must be a positive number")
        BigDecimal salary,

        @NotNull(message = "Joining date is required")
        LocalDate joiningDate,

        @NotBlank(message = "Status is required")
        @Size(max = 32, message = "Status must not exceed 32 characters")
        String status
) {
}
