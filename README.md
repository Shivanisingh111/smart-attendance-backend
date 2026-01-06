# Smart Attendance System - Backend

A Spring Boot REST API for managing employee attendance, tasks, and leave management with JWT authentication.

## 🚀 Tech Stack

- **Java 21**
- **Spring Boot 4.0.1**
- **Spring Security** - JWT Authentication
- **Spring Data JPA** - Database ORM
- **PostgreSQL** - Database
- **Flyway** - Database Migration
- **Maven** - Build tool
- **JWT (jjwt 0.11.5)** - Token generation

## 📋 Features

### ✅ Completed
- User Authentication (Register/Login)
- JWT Token-based authorization
- Role-based access control
- Attendance Management
  - Check-in/Check-out
  - Automatic hours calculation
  - Late detection (after 9:30 AM)
  - Attendance history
  - Status tracking (PRESENT, HALF_DAY, INCOMPLETE)

### 🚧 In Progress
- Task Management
- Leave Management
- Productivity Scoring
- Reports & Analytics

## 🛠️ Prerequisites

- Java 21 or higher
- PostgreSQL 16.x
- Maven 3.6+ (or use included Maven wrapper)
- Git

## 📦 Installation

### 1. Clone the Repository
```bash
git clone <repository-url>
cd smart-attendance-backend
```

### 2. Setup PostgreSQL Database

**Option A: Using psql command line**
```sql
psql -U postgres
CREATE DATABASE attendance_db;
\q
```

**Option B: Using pgAdmin**
- Open pgAdmin
- Right-click on Databases → Create → Database
- Name: `attendance_db`

### 3. Configure Database Connection

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/attendance_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD_HERE
```

**Important:** Update the password to match your PostgreSQL installation.

### 4. Install Dependencies

Using Maven wrapper (recommended):
```bash
.\mvnw.cmd clean install
```

Or using Maven:
```bash
mvn clean install
```

### 5. Run Database Migrations

Flyway will automatically run migrations on startup. Migrations are in:
```
src/main/resources/db/migration/
├── V1__init.sql          # Users, roles tables
└── V2__add_attendance.sql # Attendance table
```

### 6. Start the Application

Using Maven wrapper:
```bash
.\mvnw.cmd spring-boot:run
```

Or using Maven:
```bash
mvn spring-boot:run
```

The server will start at: **http://localhost:8080**

### 7. Verify Installation

Visit in browser: `http://localhost:8080/auth/hello`

Expected response: `Auth controller working`

## 🔐 Default Setup

The application uses `DataInitializer.java` to create default roles on startup:
- `ROLE_USER`
- `ROLE_MANAGER`
- `ROLE_ADMIN`

## 📡 API Documentation

### Authentication Endpoints

#### Register User
```http
POST /auth/register
Content-Type: application/json

{
  "username": "john",
  "email": "john@example.com",
  "password": "password123"
}

Response: 
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": { ... }
}
```

#### Login
```http
POST /auth/login
Content-Type: application/json

{
  "username": "john",
  "password": "password123"
}

Response: 
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": { ... }
}
```

### Attendance Endpoints (Protected)

**All endpoints require JWT token in Authorization header:**
```
Authorization: Bearer <your_jwt_token>
```

#### Check In
```http
POST /attendance/check-in
Content-Type: application/json

{
  "notes": "Started work on feature X" // optional
}

Response:
{
  "id": 1,
  "date": "2026-01-06",
  "checkInTime": "2026-01-06T09:15:30",
  "checkOutTime": null,
  "hoursWorked": null,
  "status": "CHECKED_IN",
  "isLate": false,
  "notes": "Started work on feature X",
  "username": "john"
}
```

#### Check Out
```http
POST /attendance/check-out
Content-Type: application/json

{
  "notes": "Completed feature X" // optional
}

Response:
{
  "id": 1,
  "date": "2026-01-06",
  "checkInTime": "2026-01-06T09:15:30",
  "checkOutTime": "2026-01-06T18:30:00",
  "hoursWorked": 9.24,
  "status": "PRESENT",
  "isLate": false,
  "notes": "Started work on feature X | Completed feature X",
  "username": "john"
}
```

#### Get Today's Attendance
```http
GET /attendance/today

Response:
{
  "id": 1,
  "date": "2026-01-06",
  "checkInTime": "2026-01-06T09:15:30",
  "checkOutTime": null,
  "hoursWorked": null,
  "status": "CHECKED_IN",
  "isLate": false,
  "notes": "...",
  "username": "john"
}
```

#### Get Attendance History
```http
GET /attendance/history?days=30

Response:
[
  {
    "id": 1,
    "date": "2026-01-06",
    "checkInTime": "2026-01-06T09:15:30",
    "checkOutTime": "2026-01-06T18:30:00",
    "hoursWorked": 9.24,
    "status": "PRESENT",
    "isLate": false,
    "notes": "...",
    "username": "john"
  },
  ...
]
```

## 🏗️ Project Structure

```
src/main/java/com/smartattendance/attendancebackend/
├── AttendanceBackendApplication.java
├── config/
│   ├── SecurityConfig.java          # Spring Security & CORS
│   └── DataInitializer.java         # Database seeding
├── controller/
│   ├── AuthController.java          # /auth/** endpoints
│   └── AttendanceController.java    # /attendance/** endpoints
├── dto/
│   ├── AuthResponse.java
│   ├── LoginRequest.java
│   ├── RegisterRequest.java
│   ├── AttendanceResponse.java
│   ├── CheckInRequest.java
│   └── CheckOutRequest.java
├── entity/
│   ├── User.java
│   ├── Role.java
│   └── Attendance.java
├── filter/
│   └── JwtAuthenticationFilter.java # JWT validation
├── repository/
│   ├── UserRepository.java
│   ├── RoleRepository.java
│   └── AttendanceRepository.java
├── service/
│   ├── AuthService.java
│   └── AttendanceService.java
└── util/
    └── JwtUtil.java                  # JWT token generation

src/main/resources/
├── application.properties
└── db/migration/
    ├── V1__init.sql
    └── V2__add_attendance.sql
```

## 🔧 Configuration

### Application Properties

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:postgresql://localhost:5432/attendance_db
spring.datasource.username=postgres
spring.datasource.password=your_password

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true

# Flyway
spring.flyway.enabled=true
spring.flyway.baseline-on-migrate=true
```

### JWT Configuration

JWT secret key is in `JwtUtil.java`:
```java
private final String SECRET = "mysecretkeymysecretkeymysecretkey";
```

**⚠️ Important:** Change this secret in production!

Token expiration: 24 hours

## 🧪 Testing with Postman

### 1. Register/Login
- POST to `/auth/register` or `/auth/login`
- Copy the `token` from response

### 2. Use Token
- Add to Headers:
  - Key: `Authorization`
  - Value: `Bearer <your_token>`

### 3. Test Attendance
- POST `/attendance/check-in`
- GET `/attendance/today`
- POST `/attendance/check-out`
- GET `/attendance/history`

## 🐛 Troubleshooting

### Database Connection Failed
```
Error: Unable to connect to database
```
**Solution:**
- Verify PostgreSQL is running
- Check database name: `attendance_db` exists
- Verify credentials in `application.properties`

### Flyway Checksum Mismatch
```
Migration checksum mismatch for migration version X
```
**Solution:**
```bash
# Option 1: Drop and recreate database
DROP DATABASE attendance_db;
CREATE DATABASE attendance_db;

# Option 2: Repair Flyway (not recommended)
.\mvnw.cmd flyway:repair
```

### Port 8080 Already in Use
```
Web server failed to start. Port 8080 was already in use.
```
**Solution:**
- Stop other application using port 8080
- Or change port in `application.properties`:
  ```properties
  server.port=8081
  ```

### JWT Token Invalid
```
403 Forbidden
```
**Solution:**
- Ensure token is in `Authorization: Bearer <token>` format
- Token might be expired (24 hours validity)
- Login again to get fresh token

## 📊 Database Schema

### Users Table
```sql
id (BIGSERIAL), username (VARCHAR), password (VARCHAR), 
email (VARCHAR), enabled (BOOLEAN)
```

### Roles Table
```sql
id (BIGSERIAL), name (VARCHAR)
```

### Attendance Table
```sql
id (BIGSERIAL), user_id (BIGINT), date (DATE),
check_in_time (TIMESTAMP), check_out_time (TIMESTAMP),
hours_worked (DOUBLE PRECISION), status (VARCHAR),
is_late (BOOLEAN), notes (TEXT)
```

## 🚀 Deployment

### Build JAR
```bash
.\mvnw.cmd clean package
```

JAR file location: `target/attendance-backend-0.0.1-SNAPSHOT.jar`

### Run JAR
```bash
java -jar target/attendance-backend-0.0.1-SNAPSHOT.jar
```

### Docker (Optional)
```dockerfile
# Dockerfile example
FROM openjdk:21-jdk-slim
COPY target/*.jar app.jar
ENTRYPOINT ["java","-jar","/app.jar"]
```

## 📝 Development Notes

- Late detection threshold: 9:30 AM (configurable in `AttendanceService.java`)
- Status calculation:
  - PRESENT: ≥8 hours
  - HALF_DAY: 4-8 hours
  - INCOMPLETE: <4 hours
- CORS enabled for `http://localhost:3000`

## 🤝 Contributing

1. Create feature branch
2. Make changes
3. Test thoroughly
4. Create pull request


**Last Updated:** January 2026
