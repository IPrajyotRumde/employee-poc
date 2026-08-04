package com.sample.controller;

import com.sample.dto.EmployeeCreateRequest;
import com.sample.dto.EmployeeResponse;
import com.sample.dto.EmployeeUpdateRequest;
import com.sample.dto.PagedResult;
import com.sample.service.EmployeeService;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.annotation.*;
import io.micronaut.validation.Validated;

import jakarta.annotation.Nullable;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import java.net.URI;

@Validated
@Controller("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    @Inject
    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @Post
    public HttpResponse<EmployeeResponse> create(@Body @Valid EmployeeCreateRequest request) {
        EmployeeResponse created = service.create(request);
        return HttpResponse.created(created).headers(headers -> headers.location(URI.create("/api/employees/" + created.id())));
    }

    @Get
    public PagedResult<EmployeeResponse> list(
            @QueryValue(defaultValue = "0") int page,
            @QueryValue(defaultValue = "10") int size,
            @QueryValue(defaultValue = "createdDate") String sort,
            @QueryValue(defaultValue = "desc") String direction,
            @QueryValue(defaultValue = "") String query,
            @QueryValue @Nullable String department,
            @QueryValue @Nullable String designation,
            @QueryValue @Nullable String status
    ) {
        return service.search(query, department, designation, status, page, size, sort, direction);
    }

    @Get("/{id}")
    public EmployeeResponse getById(Long id) {
        return service.findById(id);
    }

    @Put("/{id}")
    public EmployeeResponse update(Long id, @Body @Valid EmployeeUpdateRequest request) {
        return service.update(id, request);
    }

    @Delete("/{id}")
    public HttpResponse<Void> delete(Long id) {
        service.delete(id);
        return HttpResponse.noContent();
    }

    @Get("/search")
    public PagedResult<EmployeeResponse> search(
            @QueryValue(defaultValue = "0") int page,
            @QueryValue(defaultValue = "10") int size,
            @QueryValue(defaultValue = "createdDate") String sort,
            @QueryValue(defaultValue = "desc") String direction,
            @QueryValue(defaultValue = "") String query,
            @QueryValue @Nullable String department,
            @QueryValue @Nullable String designation,
            @QueryValue @Nullable String status
    ) {
        return service.search(query, department, designation, status, page, size, sort, direction);
    }
}
