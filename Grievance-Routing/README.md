# Intelligent Public Grievance Routing System

A complete backend system built with **Spring Boot**, **JPA/Hibernate**, and **MySQL** that receives public grievances, intelligently routes them to the correct government department using keyword-based machine learning classification.

## 🎯 Features

✅ **Citizen Registration** - Citizens can register with their details  
✅ **Grievance Registration** - Submit grievances with detailed information  
✅ **Intelligent Routing** - Automatic ML-based routing to correct department  
✅ **Status Tracking** - Track grievance status through different stages  
✅ **Department Management** - Manage departments and their keyword mappings  
✅ **RESTful APIs** - Full REST API for all operations  
✅ **Exception Handling** - Global exception handler with proper error messages  
✅ **Validation** - Input validation using Jakarta Bean Validation  
✅ **Database Persistence** - JPA/Hibernate with MySQL  
✅ **Logging** - SLF4J with Logback logging  

## 🏗️ Tech Stack

- **Backend Framework**: Spring Boot 4.0.2
- **Language**: Java 21
- **Database**: MySQL 8.0+ / PostgreSQL
- **ORM**: Hibernate/JPA
- **API Style**: RESTful with JSON
- **Validation**: Jakarta Bean Validation
- **Logging**: SLF4J + Logback
- **Build Tool**: Maven
- **ML Approach**: Keyword-based classification with CSV training data
- **Additional Libraries**: 
  - Apache Commons CSV
  - Smile ML Library
  - Lombok (for reducing boilerplate)
  - Jackson (JSON processing)

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.8.0 or higher
- MySQL 8.0+ or PostgreSQL
- IDE: IntelliJ IDEA / Eclipse / VS Code

## 🚀 Quick Start

### 1. Clone/Extract the Project
```bash
cd "C:\Users\ADMIN\Downloads\Grievance Routing\Grievance-Routing"
```

### 2. Create Database
```sql
CREATE DATABASE grievance_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Configure Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/grievance_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
```

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 🔗 API Endpoints

### Base URL: `http://localhost:8080/api`

### Citizens
- `POST /citizens/register` - Register a new citizen
- `GET /citizens/{id}` - Get citizen by ID
- `GET /citizens/email/{email}` - Get citizen by email

### Grievances
- `POST /grievances/register` - Register a new grievance (auto-routed)
- `GET /grievances/{id}` - Get grievance by ID
- `GET /grievances/by-user/{email}` - Get all grievances by citizen
- `GET /grievances/by-department/{departmentId}` - Get grievances by department
- `PUT /grievances/update-status` - Update grievance status
- `GET /grievances/{id}/status-history` - Get status history
- `GET /grievances/status/pending` - Get all pending grievances

### Departments
- `POST /departments` - Create a department
- `GET /departments` - Get all active departments
- `GET /departments/{id}` - Get department by ID
- `PUT /departments/{id}` - Update department
- `DELETE /departments/{id}` - Deactivate department

## 📊 Database Schema

### Entities Created
1. **Citizen** - Stores citizen information
2. **Grievance** - Stores grievance details with routing info
3. **Department** - Stores department information with keywords
4. **GrievanceStatus** - Enum for grievance statuses
5. **GrievanceStatusLog** - Tracks status changes

All tables are automatically created by Hibernate (ddl-auto=update).

## 🤖 Machine Learning / Intelligent Routing

### How It Works

1. **CSV Training Data** (`src/main/resources/ml_data/training_data.csv`)
   - Contains examples of grievances mapped to departments
   - Format: `grievance_text, department_name`

2. **Department Keywords**
   - Each department has a comma-separated list of keywords
   - Example: "road, pothole, street, highway, transportation"

3. **Routing Algorithm**
   - When a grievance is registered:
     1. Extract title + description
     2. Match against department keywords
     3. Calculate match score for each department
     4. Assign to department with highest score
     5. If confidence < 60%, assign to "General Administration"

4. **Confidence Score**
   - Range: 0.0 to 1.0
   - Stored in `grievance.routing_confidence`
   - Used for prioritization and escalation

### Example
**Grievance**: "Pothole on Main Street causing vehicle damage"
- **Matched Keywords**: "pothole", "street"
- **Best Match**: Road and Transportation (2 keywords matched)
- **Confidence**: 0.95
- **Result**: Auto-routed to "Road and Transportation" department

## 📝 Sample Data Setup

### 1. Create Departments
```json
POST http://localhost:8080/api/departments

{
  "name": "Road and Transportation",
  "description": "Handles road-related grievances",
  "email": "road@municipality.gov",
  "phoneNumber": "0123456789",
  "keywords": "road, pothole, street, highway, transportation, vehicle, traffic",
  "active": true
}
```

Repeat for other departments:
- Water and Sanitation
- Sanitation and Waste Management
- Urban Development and Planning
- Education
- Power and Electricity
- Law and Order
- Health and Public Health
- Environmental Protection
- General Administration

### 2. Register a Citizen
```json
POST http://localhost:8080/api/citizens/register

{
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "9876543210",
  "address": "123 Main Street",
  "district": "Downtown",
  "city": "New York"
}
```

### 3. Register a Grievance (Will Be Auto-Routed)
```json
POST http://localhost:8080/api/grievances/register

{
  "citizenEmail": "john@example.com",
  "title": "Pothole on Main Street",
  "description": "Large pothole causing vehicle damage and accidents",
  "category": "Infrastructure",
  "location": "Main Street, Downtown",
  "priority": "HIGH"
}
```

**Response**: Grievance will be automatically routed to "Road and Transportation" department!

## 📦 Project Structure

```
src/main/
├── java/ADproject/Grievance/Routing/
│   ├── Entity/                  # JPA Entities
│   ├── DTO/                     # Data Transfer Objects
│   ├── Repository/              # Spring Data JPA Repositories
│   ├── Service/                 # Business Logic Services
│   ├── Controller/              # REST API Controllers
│   ├── ML/                      # Machine Learning/Routing Logic
│   ├── Config/                  # Configuration Classes
│   ├── Exception/               # Exception Handling
│   └── GrievanceRoutingApplication.java
└── resources/
    ├── application.properties
    └── ml_data/
        └── training_data.csv

pom.xml                         # Maven Dependencies
API_DOCUMENTATION.md            # Full API Documentation
README.md                       # This file
```

## 🔍 API Response Format

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { /* actual data */ },
  "errorCode": null
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "errorCode": "ERROR_CODE"
}
```

## 🛡️ Validation Rules

### Citizen
- **Name**: Required, max 100 chars
- **Email**: Required, valid email format, unique
- **Phone**: Required, max 15 chars

### Grievance
- **Title**: Required, max 200 chars
- **Description**: Required, any length
- **Priority**: LOW, MEDIUM, HIGH (default: MEDIUM)
- **Category**: Optional
- **Attachment**: Optional file path

### Department
- **Name**: Required, unique, max 100 chars
- **Keywords**: Comma-separated, max 1000 chars

## 🔐 Status Workflow

```
REGISTERED (Initial)
    ↓
ASSIGNED (Routed to Department)
    ↓
IN_PROGRESS (Being worked on)
    ↓
RESOLVED (Issue fixed)
    ↓
CLOSED (Case closed)

Alternative Paths:
    ↓
REJECTED (Not valid)
    ↓
ESCALATED (Needs higher authority)
```

## 📊 Database Queries

### Get grievances by status
```java
List<Grievance> inProgress = grievanceService.getGrievancesByStatus(GrievanceStatus.IN_PROGRESS);
```

### Get pending grievances
```java
List<Grievance> pending = grievanceService.getPendingGrievances();
```

### Get grievances by department
```java
List<Grievance> deptGrievances = grievanceService.getGrievancesByDepartment(departmentId);
```

## 🧪 Testing the APIs

Using Postman or cURL:

### Register Citizen
```bash
curl -X POST http://localhost:8080/api/citizens/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Smith",
    "email": "jane@example.com",
    "phoneNumber": "9999999999",
    "district": "Downtown",
    "city": "Boston"
  }'
```

### Register Grievance
```bash
curl -X POST http://localhost:8080/api/grievances/register \
  -H "Content-Type: application/json" \
  -d '{
    "citizenEmail": "jane@example.com",
    "title": "Water pipe burst",
    "description": "Main water pipe burst causing no water supply",
    "location": "Oak Street",
    "priority": "HIGH"
  }'
```

### Get All Departments
```bash
curl http://localhost:8080/api/departments
```

## ⚙️ Configuration

### application.properties

```properties
# Server
server.port=8080
server.servlet.context-path=/api

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/grievance_db
spring.datasource.username=root
spring.datasource.password=root

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Logging
logging.level.root=INFO
logging.level.ADproject.Grievance.Routing=DEBUG

# File Upload
spring.servlet.multipart.max-file-size=10MB
spring.servlet.multipart.max-request-size=10MB

# ML Model
ml.model.csv.path=classpath:ml_data/training_data.csv
```

## 🐛 Troubleshooting

### Database Connection Issues
```
Error: SQLException: Access denied for user 'root'@'localhost'
```
✅ Solution: Check MySQL credentials in `application.properties`

### Port Already in Use
```
Error: Address already in use: bind
```
✅ Solution: Change port in `application.properties`:
```properties
server.port=8081
```

### Lombok @Slf4j Error
```
Error: package lombok.extern.slf4j does not exist
```
✅ Solution: Run `mvn clean install` to download SLF4J and Logback dependencies

## 📈 Future Enhancements

1. ✨ JWT Authentication & Authorization
2. 🤖 Advanced ML Models (TensorFlow integration)
3. 📧 Email notifications for updates
4. 📱 SMS notifications
5. 📊 Analytics & reporting dashboard
6. 👥 User roles (Citizen, Department Admin, System Admin)
7. 🔍 Advanced search and filtering
8. 📎 File upload for attachments
9. ⏱️ SLA tracking and escalation
10. 🔄 Workflow automation

## 📚 Documentation

- **API Documentation**: See `API_DOCUMENTATION.md`
- **Database Schema**: See API_DOCUMENTATION.md (Database Schema section)
- **Architecture**: See API_DOCUMENTATION.md (Architecture Overview section)

## 📞 Support

For issues or questions:
1. Check the logs: `target/logs/`
2. Verify database connection
3. Ensure all dependencies are installed: `mvn clean install`
4. Check API_DOCUMENTATION.md for endpoint details

## 📄 License

This project is part of the Public Grievance Routing System initiative.

## ✅ Checklist

- [x] Entity classes (Citizen, Grievance, Department, etc.)
- [x] Repository layer (Spring Data JPA)
- [x] Service layer (Business logic)
- [x] REST Controllers (All endpoints)
- [x] ML/Routing component (Keyword-based)
- [x] DTOs (Request/Response)
- [x] Exception handling
- [x] Validation
- [x] Database configuration
- [x] Logging (SLF4J)
- [x] API Documentation
- [x] Sample CSV for ML training

---

**Built with ❤️ using Spring Boot 4.0.2 and Java 21**

