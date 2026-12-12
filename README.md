# BankingApp

A Banking Administration Backend Application built with Java and Spring Boot.

## About The Project

BankingApp is a backend application developed as a personal learning project to explore backend development using the Spring Boot ecosystem. The project implements a structured banking backend system with employee authentication, customer management, and core banking transaction processing.

This project originally started as a simple Java application without Spring Boot. As the project evolved, it was gradually migrated and refactored to adopt Spring Boot and its ecosystem to improve code organization, maintainability, and scalability.

The main goal of this project is to build a structured banking backend system while learning and implementing industry-standard backend development practices.

## Tech Stack

| Component | Technology / Version |
|-----------|---------------------|
| **Language** | Java 25 |
| **Framework** | Spring Boot 4.2.0 |
| **Build Tool** | Maven |
| **Database** | MySQL (MySQL Connector/J runtime) |
| **ORM** | Spring Data JPA / Hibernate 7.4.17.Final |
| **Security** | Spring Security 6.x, JWT (Nimbus JOSE+JWT 10.11), BCrypt |
| **Session Store** | Redis (Spring Data Redis, Lettuce client) |
| **Validation** | Jakarta Bean Validation (Hibernate Validator) |
| **Mapping** | MapStruct 1.6.3 |
| **Testing** | JUnit 5, Testcontainers 2.0.5 (MySQL), Mockito |
| **Code Quality** | Lombok 1.18.48, Checkstyle (Google) |
| **External API** | Antideo Email Validation (RestClient) |

## Implemented Features

### Employee Authentication & Authorization
- **Employee Registration** - Admin CS / Super Admin only; validates unique employeeId, username; BCrypt password encoding
- **Employee Login** - JWT token generation (HS256/HS384/HS512 based on key length); HttpOnly, Secure, SameSite=Lax cookie; 30-minute sliding expiration
- **Single Session Enforcement** - Prevents concurrent logins; new login invalidates existing session
- **Logout** - Invalidates Redis session and clears auth cookie
- **Auth Status Check** - `/api/auth/status` endpoint verifies active session
- **Role-Based Access Control** - Three roles: `Super Admin`, `Admin CS`, `Admin Teller`
- **Account Role Update** - Admin CS / Super Admin can modify employee role
- **Account Deletion** - With authorization and session-in-use validation
- **List All Employee Accounts** - Joined view with employee profile, username, role

### Employee Management (Profile Data)
- **Add Employee** - Auto-generates employee ID (BRM{n}); full profile data
- **List Employees** - Summary view (ID, name, gender, position)
- **Get Employee by ID** - Full profile details
- **Get My Profile** - `/api/employees/me` for authenticated user
- **Update Employee** - Full profile update with authorization
- **Delete Employee** - Cascades to EmployeeAccount; authorization required

### Customer Management
- **Register Customer** - NIK uniqueness; email validation via Antideo API; risky email rejection
- **List All Customers** - Full profile with timestamps
- **Get Customer by NIK** - Full profile details
- **Update Customer** - Conditional email re-validation (only if changed)
- **Delete Customer** - Authorization required (Admin CS / Super Admin)

### Banking Transactions
- **Inter-Account Transfer** - Same-bank transfer; sender != receiver validation; balance deduction/credit; transaction history recording
- **Cash Withdrawal (ATM)** - ATM metadata (ATM ID, terminal ID, reference number, dispense status); minimum balance enforcement (100,000)
- **Cash Withdrawal (Teller)** - Teller metadata (withdrawer identity, name, slip number, branch, teller ID); teller ID must match authenticated user
- **Cash Deposit (Walk-in)** - Depositor identity, name, branch, description; deposit slip number generation; teller ID from auth context
- **Inter-Account Cash Deposit** - Deposit from one account to another (internal)
- **Transaction History** - Auto-generated transaction IDs (TX-YYYYMMDDHHMMSS-UUID); transaction types: TRANSFER_SESAMA, CASH_WITHDRAWAL, CASH_DEPOSIT, CASH_DEPOSIT_TO

### Reference Data Management
- **Bank Code CRUD** - Bank code, name, SWIFT code
- **Country Phone Code CRUD** - ISO code, country name, dialing code
- **Region Hierarchy** - Country → State → City → District → Sub-district; hierarchical query endpoints
- **Role Account CRUD** - Role management with auto-generated IDs (R{nn})

### Security Infrastructure
- JWT authentication filter (cookie-based token extraction)
- BCrypt password encoding
- CORS restricted to `http://localhost:3000`, `http://localhost:5173`
- Global exception handler with standardized error responses
- Public endpoint: `POST /api/auth/login`
- All other endpoints require authentication

## Project Architecture

### Layered Structure
```
Controller → Service (Interface + Implementation) → Repository → Entity
```

### Package Organization
```
org.example
├── config           # Security, CORS, JWT Filter, RestClient
├── controller       # REST endpoints (8 controllers)
├── dto              # Request/Response DTOs + common records
│   ├── common       # ApiResponse, TransactionHistoryCommand
│   ├── request      # 10 request DTOs
│   └── response     # 16 response DTOs
├── entity           # 13 JPA entities
├── enums            # 13 enums (messages, types, statuses, methods)
├── exception        # GlobalExceptionHandler
├── repository       # 13 Spring Data JPA repositories
├── service          # 13 service interfaces
├── service.implementation  # 13 service implementations
├── util             # TransactionValidationUtil, AuthenticationUtil
└── util.implementation   # Implementations
```

### Key Design Patterns
- **Service Interface/Implementation** - All business logic behind interfaces for testability
- **DTO Pattern** - Request/Response DTOs separate API contract from domain model
- **Transactional Boundaries** - `@Transactional` on mutating service methods
- **Centralized Authorization** - `AuthorizationValidatorService` for role/permission checks
- **Validation Separation** - `TransactionValidationUtil` for transaction-specific rules
- **Redis Session Management** - Sliding expiration, single-session enforcement

## Database Design

### Entities & Relationships

```
Employee (1) ───── (1) EmployeeAccount (N) ── (1) RoleAccount
Customer (1) ───── (1) BankAccount
Customer (1) ───── (1) CustomerCredential
TransactionHistory (1) ── (0..1) CashDeposit
TransactionHistory (1) ── (0..1) CashWithdrawalAtm
TransactionHistory (1) ── (0..1) CashWithdrawalTeller
Region (self-contained hierarchy)
BankCode, CountryCodePhone (reference data)
```

### Key Tables
| Entity | Table | Primary Key |
|--------|-------|-------------|
| Employee | `employee` | `employee_id` |
| EmployeeAccount | `employee_accounts` | `employee_id` |
| RoleAccount | `role` | `role_id` |
| Customer | `customers` | `nik` |
| CustomerCredential | `customer_credential` | `credential_id` |
| BankAccount | `bank_accounts` | `account_number` |
| BankCode | `bank_code` | `code_bank` |
| TransactionHistory | `transaction_history` | `transaction_id` |
| CashDeposit | `cash_deposit` | `deposit_id` |
| CashWithdrawalAtm | `cash_withdrawal_atm` | `withdrawal_id` |
| CashWithdrawalTeller | `cash_withdrawal_teller` | `withdrawal_id` |
| CountryCodePhone | `country_codes_phone` | `iso_code` |
| Region | `region` | `region_code` |

> **Note:** The test schema (`src/test/resources/schema.sql`) currently has table name mismatches with entity `@Table` annotations. Production deployment requires aligned schema.

## API Endpoints

### Authentication (`/api/auth`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/register` | Admin CS / Super Admin | Register employee account |
| POST | `/login` | Public | Employee login; sets HttpOnly cookie |
| GET | `/accounts` | Authenticated | List all employee accounts |
| GET | `/account/{employeeId}` | Authenticated | Get account by employee ID |
| PUT | `/{employeeId}/role` | Admin CS / Super Admin | Update employee role |
| DELETE | `/account/{employeeId}` | Admin CS / Super Admin | Delete employee account |
| POST | `/logout` | Authenticated | Logout; invalidate session |
| GET | `/status` | Any | Check authentication status |

### Employees (`/api/employees`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/` | Authenticated | Add employee profile |
| GET | `/` | Authenticated | List all employees (summary) |
| GET | `/{employeeId}` | Authenticated | Get employee by ID (full) |
| GET | `/me` | Authenticated | Get authenticated user profile |
| PUT | `/{employeeId}` | Authenticated | Update employee profile |
| DELETE | `/{employeeId}` | Authenticated | Delete employee (cascades) |

### Customers (`/api/customers`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/register` | Admin CS / Super Admin | Register customer |
| GET | `/` | Authenticated | List all customers |
| GET | `/{nik}` | Authenticated | Get customer by NIK |
| PUT | `/{nik}` | Admin CS / Super Admin | Update customer |
| DELETE | `/{nik}` | Admin CS / Super Admin | Delete customer |

### Teller Transactions (`/api/teller/transaction`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/cash/deposit` | Admin Teller / Super Admin | Process cash deposit |

### Bank Codes (`/api/bank-code`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| GET | `/bankname` | Authenticated | List all bank names |

### Region (`/api/region`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/add` | Authenticated | Add region entry |
| GET | `/{regionCode}` | Authenticated | Get region by code |
| DELETE | `/{regionCode}` | Authenticated | Delete region |
| GET | `/getCountries` | Authenticated | List all countries |
| GET | `/getStates` | Authenticated | List states for country |
| GET | `/getCities` | Authenticated | List cities for country+state |
| GET | `/getDistrict` | Authenticated | List districts for country+state+city |
| GET | `/getSubdistrict` | Authenticated | List subdistricts for full hierarchy |
| GET | `/getAllCity` | Authenticated | List all states (misnamed) |

### Country Phone Codes (`/api/code-phone`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/add` | Admin CS / Super Admin | Add country phone code |
| GET | `/` | Authenticated | List all country phone codes |
| PUT | `/{isoCode}` | Admin CS / Super Admin | Update country phone code |
| DELETE | `/{isoCode}` | Admin CS / Super Admin | Delete country phone code |

### Role Accounts (`/api/role-account`)
| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| POST | `/add` | Admin CS / Super Admin | Add role |
| GET | `/` | Authenticated | List all roles |
| PUT | `/{roleId}` | Admin CS / Super Admin | Update role |
| DELETE | `/{roleId}` | Admin CS / Super Admin | Delete role |

## Request/Response Examples

### Employee Registration
**POST** `/api/auth/register`
```json
{
  "employeeId": "EMP001",
  "username": "johndoe",
  "password": "SecurePass123!",
  "roleId": "R02"
}
```
**Response** (201 Created)
```json
{
  "success": true,
  "message": "Account with username johndoe has been successfully registered",
  "data": {
    "employeeId": "EMP001",
    "username": "johndoe",
    "roleId": "R02"
  }
}
```

### Employee Login
**POST** `/api/auth/login`
```json
{
  "username": "johndoe",
  "password": "SecurePass123!"
}
```
**Response** (200 OK) - Sets `accessToken` HttpOnly cookie
```json
{
  "message": "Login success!"
}
```

### Customer Registration
**POST** `/api/customers/register`
```json
{
  "nik": "3201010101010001",
  "fullName": "John Doe",
  "placeOfBirth": "Jakarta",
  "dateOfBirth": "1990-05-15",
  "phoneNumber": "081234567890",
  "gender": "MALE",
  "identityAddress": "Jl. Identity No. 1",
  "currentAddress": "Jl. Current No. 1",
  "emailAddress": "john@example.com",
  "nationality": "Indonesian",
  "maritalStatus": "SINGLE",
  "motherMaidenName": "MotherName"
}
```
**Response** (201 Created)
```json
{
  "success": true,
  "message": "Customer registered successfully!",
  "data": {
    "nik": "3201010101010001",
    "fullName": "John Doe",
    "emailAddress": "john@example.com",
    "createdAt": "2026-12-12T06:00:00Z",
    "updatedAt": "2026-12-12T06:00:00Z"
  }
}
```

### Cash Deposit
**POST** `/api/teller/transaction/cash/deposit`
```json
{
  "depositorIdentityNumber": "3201010101010001",
  "depositorName": "John Doe",
  "branchName": "Jakarta Pusat",
  "description": "Cash deposit",
  "receiverAccountNumber": "ACC001",
  "amount": 500000
}
```
**Response** (201 Created)
```json
{
  "success": true,
  "message": "Transaction Success",
  "data": {
    "transactionId": "TX-20261212060000-A1B2C3D4",
    "senderAccountNumber": "SENDER/RECEIVER",
    "senderBank": "BANK NAME",
    "receiverAccountNumber": "ACC001",
    "receiverBank": "BANK NAME",
    "amount": 500000,
    "transactionType": "CASH_DEPOSIT",
    "status": "SUCCESS",
    "createdAt": "2026-12-12T06:00:00Z"
  }
}
```

### Standard Error Response
```json
{
  "success": false,
  "message": "Error description",
  "data": null
}
```
HTTP Status codes: 400 (validation), 401 (unauthorized), 403 (forbidden), 404 (not found), 409 (conflict), 500 (internal error)

## Configuration

### Required Environment Variables
| Variable | Description | Required |
|----------|-------------|----------|
| `DB_URL` | MySQL JDBC URL (e.g., `jdbc:mysql://localhost:3306/banking`) | Yes |
| `DB_USERNAME` | Database username | Yes |
| `DB_PASSWORD` | Database password | Yes |
| `JWT_SECRET` | JWT signing key (min 32 bytes for HS256) | Yes |
| `ANTIDEO_API_KEY` | Antideo Email Validation API key | Yes (for customer registration) |
| `ANTIDEO_API_BASE_URL` | Antideo API base URL (default: `https://api.antideo.com`) | No |

### Application Properties (`src/main/resources/application.properties`)
```properties
# Database
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

# HikariCP
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=60000

# Hibernate / JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.open-in-view=false
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

# JWT
jwt.secret=${JWT_SECRET}

# Cookie Security (set to true in production)
app.security.cookie.secure=false

# Redis
spring.data.redis.host=127.0.0.1
spring.data.redis.port=6380

# Antideo Email Validation
antideo.api.base-url=https://api.antideo.com
antideo.api.key=${ANTIDEO_API_KEY}
```

### Example Configuration (`src/main/resources/application.properties.example`)
```properties
# Database
spring.datasource.url=jdbc:mysql://localhost:3306/banking
spring.datasource.username=root
spring.datasource.password=YOUR_DB_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# HikariCP
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.connection-timeout=30000
spring.datasource.hikari.idle-timeout=60000

# Hibernate / JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect

# JWT
jwt.secret=YOUR_JWT_SECRET_KEY_AT_LEAST_32_BYTES

# Logging
logging.level.org.springframework.security=DEBUG
```

## Running the Application

### Prerequisites
- Java 25+
- Maven 3.9+
- MySQL 8.0+
- Redis 7.0+
- Docker (for integration tests)

### Local Development
1. Start MySQL and Redis
2. Create database: `CREATE DATABASE banking;`
3. Set environment variables (see Configuration)
4. Run: `mvn spring-boot:run`

### Using Maven
```bash
# Compile
mvn compile

# Run tests (requires Docker for Testcontainers)
mvn test

# Package
mvn package

# Run JAR
java -jar target/BankingApp-0.0.1-SNAPSHOT.jar
```

## Testing

### Test Structure
- **Unit Tests**: `BycryptTest` (BCrypt validation)
- **Integration Tests**: Testcontainers MySQL + Spring Boot Test
  - `AuthEmployeeServiceIntegrationTest` (27 tests)
  - `CustomerServiceIntegrationTest` (18 tests)
  - `EmployeeManagementServiceIntegrationTest`
  - `CashWithdrawalAtmServiceIntegrationTest`
  - `CashWithdrawalTellerServiceIntegrationTest`
  - Repository tests (12 classes)

### Running Tests
```bash
# Requires Docker daemon running
mvn test
```

> **Note:** Integration tests use Testcontainers with MySQL 8.4. Docker must be available. Tests will fail with "Could not find a valid Docker environment" if Docker is not running.

### Test Configuration
- Test profile: `application-test.properties`
- Testcontainers: MySQL 8.4 with `schema.sql` initialization
- Dynamic properties: JWT secret, Antideo test key, `ddl-auto=create-drop`

## Known Limitations

1. **Single-Bank Only** - All transactions assume same bank (`MY_BANK_NAME` constant); no inter-bank transfer support
2. **Customer Authentication Incomplete** - `CustomerCredential` entity and repository exist, but no login/registration endpoints for customers
3. **No Idempotency** - Transaction endpoints lack idempotency key support
4. **No Transaction History Query API** - No endpoint to retrieve transaction history for accounts/customers
5. **Schema Mismatch** - Test `schema.sql` table names don't match entity `@Table` annotations
6. **Hardcoded JWT Secret Default** - `application.properties` contains a default secret; must be overridden in production
7. **Cookie Secure Defaults to False** - `app.security.cookie.secure=false`; must be set to `true` in production
8. **Race Condition in ID Generation** - `EmployeeManagementService` and `RoleAccountService` use `findAll()` for ID generation (not thread-safe)
9. **No Optimistic Locking on BankAccount** - Concurrent balance updates may cause lost updates
10. **No Rate Limiting** - Login and API endpoints lack brute-force protection
11. **No Audit Logging** - Sensitive operations not audited
12. **Entity Exposure in 3 Controllers** - `AuthEmployeeController`, `CustomerController`, `RoleAccountController` return entities directly instead of DTOs

## Project Goals

This project is continuously developed with a focus on:

- Clean and maintainable code structure
- Separation of concerns between application layers
- Repository and service layer design
- Industry-standard security practices (JWT, Redis sessions, BCrypt)
- Comprehensive integration testing with Testcontainers

## License

This project is for educational purposes.