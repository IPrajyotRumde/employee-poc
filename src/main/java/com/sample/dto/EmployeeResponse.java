package com.sample.dto;

import io.micronaut.serde.annotation.Serdeable;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Serdeable
public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String email,
        String mobile,
        String department,
        String designation,
        BigDecimal salary,
        LocalDate joiningDate,
        String status,
        Instant createdDate,
        Instant updatedDate
) {
}
