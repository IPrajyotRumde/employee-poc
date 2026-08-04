
CREATE TABLE employee (
    id BIGSERIAL PRIMARY KEY,
    employee_code VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    mobile VARCHAR(20) NOT NULL,
    department VARCHAR(80) NOT NULL,
    designation VARCHAR(80) NOT NULL,
    salary NUMERIC(15, 2) NOT NULL,
    joining_date DATE NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_date TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_date TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_employee_department ON employee(department);
CREATE INDEX idx_employee_designation ON employee(designation);
CREATE INDEX idx_employee_status ON employee(status);
