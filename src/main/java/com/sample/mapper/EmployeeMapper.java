package com.sample.mapper;

import com.sample.dto.EmployeeCreateRequest;
import com.sample.dto.EmployeeResponse;
import com.sample.dto.EmployeeUpdateRequest;
import com.sample.entity.Employee;

import java.time.Instant;

public final class EmployeeMapper {

    private EmployeeMapper() {
    }

    public static EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getMobile(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getSalary(),
                employee.getJoiningDate(),
                employee.getStatus(),
                employee.getCreatedDate(),
                employee.getUpdatedDate()
        );
    }

    public static Employee toEntity(EmployeeCreateRequest request) {
        Employee employee = new Employee();
        employee.setEmployeeCode(request.employeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setMobile(request.mobile());
        employee.setDepartment(request.department());
        employee.setDesignation(request.designation());
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setStatus(request.status());
        return employee;
    }

    public static void updateEntity(EmployeeUpdateRequest request, Employee employee) {
        employee.setEmployeeCode(request.employeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setMobile(request.mobile());
        employee.setDepartment(request.department());
        employee.setDesignation(request.designation());
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setStatus(request.status());
    }
}
