# Employee Management System

A Spring Boot REST API project for managing employees with JWT Authentication and Role-Based Authorization.

## Features

- JWT Authentication & Authorization
- User Registration and Login
- Employee CRUD Operations
- Search Employees by Name
- Filter Employees by Department
- Pagination
- Sorting
- Input Validation
- Exception Handling
- MySQL Database
- Spring Security
- REST API Testing with Thunder Client / Postman

## Technologies Used

- Java 17
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- JWT
- Lombok

## API Endpoints

### Authentication
- POST /api/auth/register
- POST /api/auth/login

### Employees
- GET /api/employees
- GET /api/employees/{id}
- POST /api/employees
- PUT /api/employees/{id}
- DELETE /api/employees/{id}

## How to Run

1. Clone the repository
2. Configure MySQL in `application.properties`
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Test APIs using Thunder Client or Postman.

## Author

**Pravin Tiwari**
