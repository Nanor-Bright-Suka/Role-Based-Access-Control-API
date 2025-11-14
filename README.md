# Inventory Management System with RBAC

## Project Overview
This project is an **Inventory Management System** with **Role-Based Access Control (RBAC)** implemented using **Spring Boot**.  
It provides secure endpoints that allow users to perform actions based on their assigned roles (e.g., `ADMIN`, `EMPLOYEE`).

---

## Features

### 1. User Authentication
- Secure login and registration using **JWT (JSON Web Tokens)**.
- Passwords are stored securely with encryption.

### 2. Role-Based Access Control (RBAC)
- **Admins** can assign roles to users and manage accounts.
- **Employees** have limited access according to their assigned roles.
- Secure APIs with role restrictions enforced using **Spring Security**.

### 3. Token Management
- Support for **Access Tokens** and **Refresh Tokens**.
- Token expiration and invalidation logic implemented for security.

### 4. Testing
- Unit and integration tests for controllers, services, and security.
- Tested using **JUnit** and **Mockito**.

---

## Technologies Used
- **Java 17+**
- **Spring Boot**
- **Spring Security**
- **JWT (JSON Web Tokens)**
- **Maven** (Build & Dependency Management)
- **PostgreSQL** (or **H2** for tests)
- **JUnit & Mockito** (Testing)
- **dotenv** (Loading environment variables)

---

## Getting Started

### Prerequisites
- Java 17 or higher
- Maven
- PostgreSQL (optional for production; H2 can be used for testing)
- Git

### Installation
1. Clone the repository:
```bash
git clone https://github.com/Nanor-Bright-Suka/Role-Based-Access-Control-API.git
cd inventory-rbac


2. Configure the environment variables

ACCESS_TOKEN_EXPIRATION_IN_MINUTES
REFRESH_TOKEN_EXPIRATION_IN_DAYS
TOKEN_SECRET

3. Build the project
  mvn clean install

4. Run the application 

 mvn spring-boot:run
```

## API Endpoints

### User Endpoints
These endpoints are available for all registered users.

| Method | Endpoint                 | Description                     |
|--------|-------------------------|---------------------------------|
| POST   | /api/v1/auth/register    | Register a new user             |
| POST   | /api/v1/auth/login       | Authenticate user and receive JWT |
| POST   | /api/v1/auth/refresh     | Get a new access and refresh token |

### Admin Endpoints
> **Access:** Admins only  

| Method | Endpoint                        | Description               |
|--------|--------------------------------|---------------------------|
| PUT    | /admin/users/{userId}/roles      | Assign roles to a user    |
| DELETE | /admin/users/{userId}            | Delete a user             |

### Employee Endpoints
> **Access:** Restricted based on assigned roles  

### Authorization
- All endpoints are protected and require a valid JWT token.
- Role-Based Access Control (RBAC) is enforced to restrict access to sensitive endpoints.


## Testing 
 **mvn test**
 - it includes 
 - Repository
 - Service
 - Controller