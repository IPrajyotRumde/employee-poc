package com.sample.controller;

import com.sample.dto.DashboardResponse;
import com.sample.service.EmployeeService;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;

import jakarta.inject.Inject;

@Controller("/api")
public class DashboardController {

    private final EmployeeService service;

    @Inject
    public DashboardController(EmployeeService service) {
        this.service = service;
    }

    @Get("/dashboard")
    public DashboardResponse dashboard() {
        return service.getDashboard();
    }
}
