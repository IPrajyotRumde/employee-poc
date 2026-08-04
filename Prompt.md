```
Act as a Principal Java Architect and Micronaut Expert.

Generate a complete, production-ready Employee Management PoC that runs locally on my machine.

The objective is to build a fully functional CRUD application first. Deployment to Docker and AWS will be done later.

====================================
TECHNOLOGY STACK
====================================
Backend
- Java 21
- Micronaut Latest
- Maven
- Micronaut Data JDBC
- PostgreSQL
- Flyway
- Jakarta Validation
- OpenAPI / Swagger
- Micronaut Management
- SLF4J + Logback

Frontend
- Angular Latest
- HTML5
- Bootstrap 5
- Typescript / JavaScript (ES6)

Database
- PostgreSQL running locally

====================================
APPLICATION
====================================
Employee Management System
Employee fields
- Employee Id (Long)
- Employee Code (AlphaNumeric)
- First Name
- Last Name
- Email
- Mobile
- Department
- Designation
- Salary
- Joining Date
- Status
- Created Date
- Updated Date

====================================
FEATURES
====================================
Implement complete CRUD functionality.

Support
- Create Employee
- View Employee
- Update Employee
- Delete Employee
- Search Employees
- Pagination
- Sorting
- Filtering

====================================
WEB UI
====================================
Serve the UI directly from Micronaut.

Use Bootstrap.
The application should contain

Dashboard
Employee List
Add Employee Modal
Edit Employee Modal
Delete Confirmation
Search Bar
Pagination
Responsive Layout
The UI must communicate with the backend using Fetch API.
No page refreshes.
Display loading spinner while API calls execute.
Use Bootstrap Toast for success and error messages.

====================================
REST APIs
====================================
Generate
POST /api/employees
GET /api/employees
GET /api/employees/{id}
PUT /api/employees/{id}
DELETE /api/employees/{id}
GET /api/employees/search
GET /api/dashboard

====================================
BACKEND
====================================
Generate complete
Controller
Service
Repository
Entity
DTO
Mapper
Validation
Exception Handling
Global Error Response
Logging
Health Endpoint
Swagger/OpenAPI

====================================
DATABASE
====================================
Generate
Flyway migration
Indexes
Constraints
Unique Email
Unique Employee Code
Sample data migration

====================================
PROJECT STRUCTURE
====================================
Generate complete project structure. @employee-poc

src/main/java/com/sample
controller
service
repository
entity
dto
mapper
config
exception
util
validation

src/main/resources
application.yml
db/migration
static
css
js
index.html

====================================
CODING STANDARDS
====================================

Follow
SOLID Principles
Layered Architecture
Constructor Injection
Clean Code
Java Records for DTOs
Reusable Components
Meaningful Logging
No duplicated code
Production-ready code

====================================
OUTPUT
====================================

Generate complete source code.
Do not generate pseudo code.
Do not omit imports.
Generate every required file.
Ensure everything compiles successfully.
Explain the purpose of every generated file.

If the response is too large, continue from the next pending file automatically until the entire project is complete.

At the end provide:
1. Folder structure
2. How to create the PostgreSQL database
3. Required SQL commands
4. Maven commands
5. How to run the application
6. Swagger URL
7. HTML UI URL
8. Health Endpoint
9. Example API requests
10. Expected output screenshots (described)
```