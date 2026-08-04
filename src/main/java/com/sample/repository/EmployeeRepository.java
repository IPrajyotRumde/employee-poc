package com.sample.repository;

import com.sample.entity.Employee;
import io.micronaut.data.annotation.Query;
import io.micronaut.data.jdbc.annotation.JdbcRepository;
import io.micronaut.data.model.Page;
import io.micronaut.data.model.Pageable;
import io.micronaut.data.model.query.builder.sql.Dialect;
import io.micronaut.data.repository.PageableRepository;
import jakarta.annotation.Nullable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@JdbcRepository(dialect = Dialect.POSTGRES)
public interface EmployeeRepository extends PageableRepository<Employee, Long> {

    Optional<Employee> findById(Long id);

    Employee save(Employee employee);

    void deleteById(Long id);

    Page<Employee> findAll(Pageable pageable);

    Optional<Employee> findByEmployeeCode(String employeeCode);

    Optional<Employee> findByEmail(String email);

    long count();

    long countByStatus(String status);

    long countByJoiningDateAfter(LocalDate afterDate);

    @Query("SELECT COALESCE(AVG(salary), 0) FROM employee")
    BigDecimal findAverageSalary();

    @Query("SELECT COUNT(DISTINCT department) FROM employee")
    long countDistinctDepartment();

    @Query(value = """
            SELECT * FROM employee emp
            WHERE (:search IS NULL OR (
                  lower(employee_code) LIKE lower(concat('%', :search, '%')) OR
                  lower(first_name) LIKE lower(concat('%', :search, '%')) OR
                  lower(last_name) LIKE lower(concat('%', :search, '%')) OR
                  lower(email) LIKE lower(concat('%', :search, '%')) OR
                  lower(department) LIKE lower(concat('%', :search, '%')) OR
                  lower(designation) LIKE lower(concat('%', :search, '%'))
            ))
            AND (:department IS NULL OR department = :department)
            AND (:designation IS NULL OR designation = :designation)
            AND (:status IS NULL OR status = :status)
            """,
            countQuery = """
            SELECT COUNT(*) FROM employee emp
            WHERE (:search IS NULL OR (
                  lower(employee_code) LIKE lower(concat('%', :search, '%')) OR
                  lower(first_name) LIKE lower(concat('%', :search, '%')) OR
                  lower(last_name) LIKE lower(concat('%', :search, '%')) OR
                  lower(email) LIKE lower(concat('%', :search, '%')) OR
                  lower(department) LIKE lower(concat('%', :search, '%')) OR
                  lower(designation) LIKE lower(concat('%', :search, '%'))
            ))
            AND (:department IS NULL OR department = :department)
            AND (:designation IS NULL OR designation = :designation)
            AND (:status IS NULL OR status = :status)
            """)
    Page<Employee> search(@Nullable String search,
                          @Nullable String department,
                          @Nullable String designation,
                          @Nullable String status,
                          Pageable pageable);
}
