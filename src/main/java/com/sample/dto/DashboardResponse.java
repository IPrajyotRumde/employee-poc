package com.sample.dto;

import io.micronaut.serde.annotation.Serdeable;

import java.math.BigDecimal;

@Serdeable
public record DashboardResponse(
        long totalEmployees,
        long activeEmployees,
        long departments,
        long recentHires,
        BigDecimal averageSalary
) {
}
