# Grievance Routing System - API Documentation

## Overview
This is a complete backend system for the Intelligent Public Grievance Routing System that receives public grievances from a frontend form, stores them in a database, and intelligently routes them to the correct government department using ML/keyword-based classification.

## Base URL
```
http://localhost:8080/api
```

---

## API Endpoints

### 1. CITIZEN MANAGEMENT

#### Register a New Citizen
**POST** `/citizens/register`

**Request:**
```json
{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "9876543210",
  "address": "123 Main Street",
  "district": "New York",
  "city": "New York City"
}
```

**Response (Success - 201):**
```json
{
  "success": true,
  "message": "Citizen registered successfully",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "9876543210",
    "address": "123 Main Street",
    "district": "New York",
    "city": "New York City"
  },
  "errorCode": null
}
```

#### Get Citizen by Email
**GET** `/citizens/email/{email}`

**Response:**
```json
{
  "success": true,
  "message": "Citizen found",
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "9876543210",
    "address": "123 Main Street",
    "district": "New York",
    "city": "New York City"
  }
}
```

#### Get Citizen by ID
**GET** `/citizens/{id}`

**Response:** Same as above

---

### 2. GRIEVANCE MANAGEMENT

#### Register a New Grievance (Auto-Routed)
**POST** `/grievances/register`

**Request:**
```json
{
  "citizenEmail": "john.doe@example.com",
  "title": "Pothole on Main Street",
  "description": "There is a large pothole on Main Street causing vehicle damage and accidents",
  "category": "Infrastructure",
  "location": "Main Street, Downtown",
  "priority": "HIGH",
  "attachmentPath": "/uploads/pothole_image.jpg"
}
```

**Response (Success - 201):**
```json
{
  "success": true,
  "message": "Grievance registered and routed successfully",
  "data": {
    "id": 1,
    "citizenEmail": "john.doe@example.com",
    "title": "Pothole on Main Street",
    "description": "There is a large pothole on Main Street causing vehicle damage and accidents",
    "category": "Infrastructure",
    "location": "Main Street, Downtown",
    "priority": "HIGH",
    "status": "ASSIGNED",
    "attachmentPath": "/uploads/pothole_image.jpg",
    "routingConfidence": 0.95,
    "assignedDepartmentId": 2,
    "assignedDepartmentName": "Road and Transportation",
    "createdAt": "2026-02-14T10:30:00",
    "updatedAt": "2026-02-14T10:30:05"
  }
}
```

#### Get Grievance by ID
**GET** `/grievances/{id}`

**Response:** Returns the grievance details (same format as above)

#### Get Grievances by Citizen Email
**GET** `/grievances/by-user/{email}`

**Response:**
```json
{
  "success": true,
  "message": "Grievances fetched successfully",
  "data": [
    {
      "id": 1,
      "citizenEmail": "john.doe@example.com",
      "title": "Pothole on Main Street",
      "description": "...",
      "status": "ASSIGNED",
      "assignedDepartmentName": "Road and Transportation",
      ...
    },
    {
      "id": 2,
      "citizenEmail": "john.doe@example.com",
      "title": "Water pipe burst",
      "description": "...",
      "status": "IN_PROGRESS",
      "assignedDepartmentName": "Water and Sanitation",
      ...
    }
  ]
}
```

#### Get Grievances by Department
**GET** `/grievances/by-department/{departmentId}`

**Response:**
```json
{
  "success": true,
  "message": "Grievances fetched successfully",
  "data": [
    {
      "id": 1,
      "citizenEmail": "john.doe@example.com",
      "title": "Pothole on Main Street",
      "status": "ASSIGNED",
      ...
    }
  ]
}
```

#### Update Grievance Status
**PUT** `/grievances/update-status`

**Query Parameters:**
- `grievanceId` (Long, required) - ID of the grievance
- `status` (GrievanceStatus, required) - New status: REGISTERED, ASSIGNED, IN_PROGRESS, RESOLVED, CLOSED, REJECTED, ESCALATED
- `remarks` (String, optional) - Additional remarks
- `updatedBy` (String, optional) - Email/ID of person updating (default: SYSTEM)

**Example:**
```
PUT /api/grievances/update-status?grievanceId=1&status=IN_PROGRESS&remarks=Work started&updatedBy=dept_admin@email.com
```

**Response:**
```json
{
  "success": true,
  "message": "Grievance status updated successfully",
  "data": {
    "id": 1,
    "status": "IN_PROGRESS",
    "updatedAt": "2026-02-14T11:45:00",
    ...
  }
}
```

#### Get Grievance Status History
**GET** `/grievances/{id}/status-history`

**Response:**
```json
{
  "success": true,
  "message": "Status history fetched successfully",
  "data": [
    {
      "id": 1,
      "grievanceId": 1,
      "status": "IN_PROGRESS",
      "remarks": "Work started",
      "updatedBy": "dept_admin@email.com",
      "timestamp": "2026-02-14T11:45:00"
    },
    {
      "id": 2,
      "grievanceId": 1,
      "status": "ASSIGNED",
      "remarks": "Routed to Road and Transportation",
      "updatedBy": "SYSTEM",
      "timestamp": "2026-02-14T10:30:05"
    }
  ]
}
```

#### Get Pending Grievances
**GET** `/grievances/status/pending`

**Response:** Array of all grievances that are not RESOLVED or CLOSED

---

### 3. DEPARTMENT MANAGEMENT

#### Create Department
**POST** `/departments`

**Request:**
```json
{
  "name": "Road and Transportation",
  "description": "Handles all road-related grievances",
  "email": "road.transport@municipality.gov",
  "phoneNumber": "0123456789",
  "keywords": "road, pothole, street, highway, transportation, vehicle, traffic",
  "active": true
}
```

**Response (Success - 201):**
```json
{
  "success": true,
  "message": "Department created successfully",
  "data": {
    "id": 1,
    "name": "Road and Transportation",
    "description": "Handles all road-related grievances",
    "email": "road.transport@municipality.gov",
    "phoneNumber": "0123456789",
    "keywords": "road, pothole, street, highway, transportation, vehicle, traffic",
    "active": true
  }
}
```

#### Get All Active Departments
**GET** `/departments`

**Response:**
```json
{
  "success": true,
  "message": "Departments fetched successfully",
  "data": [
    {
      "id": 1,
      "name": "Road and Transportation",
      "keywords": "road, pothole, street, highway, transportation, vehicle, traffic",
      ...
    },
    {
      "id": 2,
      "name": "Water and Sanitation",
      "keywords": "water, pipe, sewage, sanitation, drainage",
      ...
    }
  ]
}
```

#### Get Department by ID
**GET** `/departments/{id}`

**Response:** Single department object

#### Update Department
**PUT** `/departments/{id}`

**Request:** Same as create

**Response:** Updated department object

#### Deactivate Department
**DELETE** `/departments/{id}`

**Response:**
```json
{
  "success": true,
  "message": "Department deactivated successfully",
  "data": ""
}
```

---

## Grievance Status Values
- **REGISTERED** - Grievance just registered
- **ASSIGNED** - Assigned to a department
- **IN_PROGRESS** - Department is working on it
- **RESOLVED** - Issue has been resolved
- **CLOSED** - Case is closed
- **REJECTED** - Grievance was rejected
- **ESCALATED** - Escalated to higher authority

## Priority Values
- **LOW**
- **MEDIUM**
- **HIGH**

---

## Error Responses

### 400 Bad Request
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Email should be valid",
    "name": "Citizen name is required"
  }
}
```

### 404 Not Found
```json
{
  "success": false,
  "message": "Grievance not found"
}
```

### 500 Internal Server Error
```json
{
  "success": false,
  "message": "An unexpected error occurred"
}
```

---

## Database Schema

### Citizens Table
```sql
CREATE TABLE citizens (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100) NOT NULL UNIQUE,
  phone_number VARCHAR(15) NOT NULL,
  address VARCHAR(200),
  district VARCHAR(50),
  city VARCHAR(50),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### Grievances Table
```sql
CREATE TABLE grievances (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  citizen_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description LONGTEXT NOT NULL,
  category VARCHAR(100),
  location VARCHAR(100),
  priority ENUM('LOW', 'MEDIUM', 'HIGH') DEFAULT 'MEDIUM',
  status ENUM('REGISTERED', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED', 'REJECTED', 'ESCALATED'),
  assigned_department_id BIGINT,
  attachment_path VARCHAR(500),
  routing_confidence DOUBLE DEFAULT 0.0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (citizen_id) REFERENCES citizens(id),
  FOREIGN KEY (assigned_department_id) REFERENCES departments(id)
);
```

### Departments Table
```sql
CREATE TABLE departments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(100) NOT NULL UNIQUE,
  description VARCHAR(300),
  email VARCHAR(100),
  phone_number VARCHAR(15),
  keywords VARCHAR(1000),
  active BOOLEAN DEFAULT true
);
```

### Grievance Status Logs Table
```sql
CREATE TABLE grievance_status_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  grievance_id BIGINT NOT NULL,
  status ENUM('REGISTERED', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED', 'REJECTED', 'ESCALATED'),
  remarks LONGTEXT,
  updated_by VARCHAR(100),
  timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (grievance_id) REFERENCES grievances(id)
);
```

---

## Machine Learning / Intelligent Routing

The system uses **keyword-based routing** to automatically assign grievances to the correct department:

1. **CSV Training Data**: `src/main/resources/ml_data/training_data.csv`
   - Contains grievance examples and their corresponding departments
   - Format: `grievance_text, department_name`

2. **Department Keywords**: Each department has a comma-separated list of keywords
   - Example: "road, pothole, street, highway, transportation, vehicle, traffic"

3. **Routing Algorithm**:
   - Extracts keywords from the grievance title and description
   - Matches them against department keywords
   - Assigns to department with highest match score
   - If confidence < 60%, assigns to "General Administration"

4. **Confidence Score**: 0.0 to 1.0
   - 1.0 = Perfect match
   - 0.6 = Minimum confidence threshold
   - Below 0.6 = Routed to General Administration

---

## Setting Up the Project

### Prerequisites
- Java 21+
- MySQL 8.0+ (or PostgreSQL)
- Maven 3.8+

### Database Setup
```sql
CREATE DATABASE grievance_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

Update `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/grievance_db
spring.datasource.username=root
spring.datasource.password=your_password
```

### Running the Application
```bash
mvn clean install
mvn spring-boot:run
```

### Default Departments to Create
Via API POST `/api/departments`:
```json
[
  {"name": "Road and Transportation", "keywords": "road, pothole, street, highway, transportation, vehicle, traffic"},
  {"name": "Water and Sanitation", "keywords": "water, pipe, sewage, sanitation, drainage, tap, contaminated"},
  {"name": "Sanitation and Waste Management", "keywords": "garbage, waste, collection, cleaning, litter, sweeping"},
  {"name": "Urban Development and Planning", "keywords": "construction, encroachment, shop, park, unauthorized"},
  {"name": "Education", "keywords": "school, teacher, education, building, roof, damage, meal, lesson"},
  {"name": "Power and Electricity", "keywords": "electricity, power, light, outage, wire, pole, bulb"},
  {"name": "Law and Order", "keywords": "police, crime, theft, complaint, harassment, illegal, violence"},
  {"name": "Health and Public Health", "keywords": "health, hospital, medicine, disease, malaria, health center, clinic"},
  {"name": "Environmental Protection", "keywords": "tree, pollution, air, environment, waste, green, forest"},
  {"name": "General Administration", "keywords": "general, miscellaneous, other, unknown"}
]
```

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────┐
│                  Frontend (Not included)                 │
│              (HTML/React/Angular Form)                   │
└──────────────────────────┬──────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────┐
│          REST Controllers (HTTP Layer)                  │
│  ├─ CitizenController                                  │
│  ├─ GrievanceController                                │
│  └─ DepartmentController                               │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│          Service Layer (Business Logic)                │
│  ├─ CitizenService                                     │
│  ├─ GrievanceService                                   │
│  ├─ DepartmentService                                  │
│  └─ GrievanceRouter (ML/Routing)                       │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│        Repository Layer (Data Access)                   │
│  ├─ CitizenRepository                                  │
│  ├─ GrievanceRepository                                │
│  ├─ DepartmentRepository                               │
│  └─ GrievanceStatusLogRepository                       │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│          Database Layer (MySQL/PostgreSQL)              │
│  ├─ citizens table                                     │
│  ├─ grievances table                                   │
│  ├─ departments table                                  │
│  └─ grievance_status_logs table                        │
└─────────────────────────────────────────────────────────┘
```

---

## Project Structure
```
src/main/java/ADproject/Grievance/Routing/
├── Entity/                      # JPA Entities
│   ├── Citizen.java
│   ├── Grievance.java
│   ├── Department.java
│   ├── GrievanceStatus.java
│   └── GrievanceStatusLog.java
├── DTO/                         # Data Transfer Objects
│   ├── CitizenDTO.java
│   ├── GrievanceDTO.java
│   ├── DepartmentDTO.java
│   └── APIResponse.java
├── Repository/                  # Spring Data JPA Repositories
│   ├── CitizenRepository.java
│   ├── GrievanceRepository.java
│   ├── DepartmentRepository.java
│   └── GrievanceStatusLogRepository.java
├── Service/                     # Business Logic Services
│   ├── CitizenService.java
│   ├── GrievanceService.java
│   └── DepartmentService.java
├── Controller/                  # REST Controllers
│   ├── CitizenController.java
│   ├── GrievanceController.java
│   └── DepartmentController.java
├── ML/                          # Machine Learning / Routing
│   └── GrievanceRouter.java
├── Config/                      # Configuration
│   └── ApplicationStartup.java
├── Exception/                   # Exception Handling
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
└── GrievanceRoutingApplication.java  # Main Application Class

src/main/resources/
├── application.properties
└── ml_data/
    └── training_data.csv
```

---

## Future Enhancements
1. JWT Authentication & Authorization
2. Advanced ML models (TF, Keras, Scikit-learn via PySpring)
3. Email notifications for grievance updates
4. SMS notifications
5. Mobile app integration
6. Analytics dashboard
7. User roles (Citizen, Department Admin, System Admin)
8. Advanced search and filtering
9. File upload functionality for attachments
10. Complaint escalation workflow

