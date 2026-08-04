package com.sample.service;

import com.sample.dto.DashboardResponse;
import com.sample.dto.EmployeeCreateRequest;
import com.sample.dto.EmployeeResponse;
import com.sample.dto.EmployeeUpdateRequest;
import com.sample.dto.PagedResult;
import com.sample.entity.Employee;
import com.sample.exception.ConflictException;
import com.sample.exception.ResourceNotFoundException;
import com.sample.mapper.EmployeeMapper;
import com.sample.repository.EmployeeRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.Sort;
import io.micronaut.transaction.annotation.Transactional;

import jakarta.inject.Singleton;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Singleton
public class EmployeeService {

    private static final List<String> ALLOWED_SORT_FIELDS = List.of(
            "employeeCode",
            "firstName",
            "lastName",
            "email",
            "department",
            "designation",
            "joiningDate",
            "salary",
            "status",
            "createdDate"
    );

    private static final String DEFAULT_SORT_FIELD = "createdDate";

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public PagedResult<EmployeeResponse> search(String query, String department, String designation, String status, int page, int size, String sort, String direction) {
        String normalizedSearch = normalizeText(query);
        String normalizedDepartment = normalizeText(department);
        String normalizedDesignation = normalizeText(designation);
        String normalizedStatus = normalizeText(status);
        Sort order = toSort(sort, direction);
        Pageable pageable = Pageable.from(page, size, order);

        Page<Employee> employeePage = repository.search(normalizedSearch, normalizedDepartment, normalizedDesignation, normalizedStatus, pageable);
        List<EmployeeResponse> content = employeePage.getContent().stream().map(EmployeeMapper::toResponse).toList();
        return new PagedResult<>(content, employeePage.getTotalSize(), page, size, employeePage.getTotalPages());
    }

    public EmployeeResponse findById(Long id) {
        Employee entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
        return EmployeeMapper.toResponse(entity);
    }

    @Transactional
    public EmployeeResponse create(EmployeeCreateRequest request) {
        checkUniqueFields(request.employeeCode(), request.email(), null);
        Employee employee = EmployeeMapper.toEntity(request);
        Employee saved = repository.save(employee);
        return EmployeeMapper.toResponse(saved);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeUpdateRequest request) {
        Employee existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));

        checkUniqueFields(request.employeeCode(), request.email(), id);
        EmployeeMapper.updateEntity(request, existing);
        Employee updated = repository.save(existing);
        return EmployeeMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        if (repository.findById(id).isEmpty()) {
            throw new ResourceNotFoundException("Employee not found: " + id);
        }
        repository.deleteById(id);
    }

    public DashboardResponse getDashboard() {
        long totalEmployees = repository.count();
        long activeEmployees = repository.countByStatus("ACTIVE");
        long departments = repository.countDistinctDepartment();
        long recentHires = repository.countByJoiningDateAfter(LocalDate.now().minusDays(30));
        BigDecimal averageSalary = repository.findAverageSalary();
        if (averageSalary == null) {
            averageSalary = BigDecimal.ZERO;
        }
        return new DashboardResponse(totalEmployees, activeEmployees, departments, recentHires, averageSalary);
    }

    private Sort toSort(String sort, String direction) {
        String normalizedSort = ALLOWED_SORT_FIELDS.contains(sort) ? sort : DEFAULT_SORT_FIELD;
        if ("desc".equalsIgnoreCase(direction)) {
            return Sort.of(Sort.Order.desc(normalizedSort));
        }
        return Sort.of(Sort.Order.asc(normalizedSort));
    }

    private void checkUniqueFields(String employeeCode, String email, Long existingId) {
        repository.findByEmployeeCode(employeeCode)
                .filter(employee -> existingId == null || !employee.getId().equals(existingId))
                .ifPresent(employee -> {
                    throw new ConflictException("Employee code already exists: " + employeeCode);
                });
        repository.findByEmail(email)
                .filter(employee -> existingId == null || !employee.getId().equals(existingId))
                .ifPresent(employee -> {
                    throw new ConflictException("Email already exists: " + email);
                });
    }

    private String normalizeText(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
