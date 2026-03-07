# Quick Reference Guide - Developer Guide

## 🚀 Quick Start (5 Minutes)

### 1. Clone/Download Project
```bash
cd "C:\Users\ADMIN\Downloads\Grievance Routing\Grievance-Routing"
```

### 2. Setup Database
```sql
CREATE DATABASE grievance_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Update Credentials
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.username=root
spring.datasource.password=your_password
```

### 4. Build & Run
```bash
mvn clean install
mvn spring-boot:run
```

✅ **Application running on `http://localhost:8080/api`**

---

## 📚 Key Classes Reference

### Entity Classes
| Class | Purpose | Table |
|-------|---------|-------|
| Citizen | User information | citizens |
| Grievance | Grievance details | grievances |
| Department | Government department | departments |
| GrievanceStatusLog | Audit trail | grievance_status_logs |
| GrievanceStatus | Status enum | (part of grievance) |

### Service Classes
| Class | Methods |
|-------|---------|
| CitizenService | registerCitizen(), getCitizenByEmail(), getCitizenById() |
| GrievanceService | registerGrievance(), getGrievanceById(), getGrievancesByCitizen(), updateGrievanceStatus() |
| DepartmentService | createDepartment(), updateDepartment(), getDepartmentById(), getActiveDepartments() |

### Repository Classes
| Class | Main Methods |
|-------|--------------|
| CitizenRepository | findByEmail(), findById(), existsByEmail() |
| GrievanceRepository | findByCitizenEmail(), findByStatus(), findByAssignedDepartmentId() |
| DepartmentRepository | findByName(), findByActiveTrue() |
| GrievanceStatusLogRepository | findByGrievanceIdOrderByTimestampDesc() |

---

## 🔗 API Quick Reference

### Register Citizen
```bash
curl -X POST http://localhost:8080/api/citizens/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "phoneNumber": "9876543210",
    "district": "New York",
    "city": "NYC"
  }'
```

### Create Department
```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Road and Transportation",
    "keywords": "road, pothole, street, highway, transportation",
    "email": "road@municipality.gov",
    "active": true
  }'
```

### Register Grievance (Auto-Routed)
```bash
curl -X POST http://localhost:8080/api/grievances/register \
  -H "Content-Type: application/json" \
  -d '{
    "citizenEmail": "john@example.com",
    "title": "Pothole on Main Street",
    "description": "Large pothole causing vehicle damage",
    "location": "Main Street, Downtown",
    "priority": "HIGH"
  }'
```

### Get Grievances by Citizen
```bash
curl http://localhost:8080/api/grievances/by-user/john@example.com
```

### Get Grievances by Department
```bash
curl http://localhost:8080/api/grievances/by-department/1
```

### Update Grievance Status
```bash
curl -X PUT "http://localhost:8080/api/grievances/update-status?grievanceId=1&status=IN_PROGRESS&remarks=Work%20started&updatedBy=admin@email.com"
```

### Get Status History
```bash
curl http://localhost:8080/api/grievances/1/status-history
```

---

## 🤖 Intelligent Routing Explained

### How It Works
1. **CSV Loading**: Loads `src/main/resources/ml_data/training_data.csv`
2. **Keyword Extraction**: Gets department keywords from database
3. **Matching**: Matches grievance text against department keywords
4. **Scoring**: Calculates confidence score (0.0 - 1.0)
5. **Assignment**: Assigns to department with highest score
6. **Fallback**: If score < 0.6, assigns to "General Administration"

### Example
```
Input: "Pothole on Main Street causing vehicle damage"
Matches: "pothole" (road dept), "street" (road dept)
Score: 0.95 (2/2 keywords matched)
Result: → Road and Transportation Department
```

### Adding New Departments
1. Create department with keywords via API
2. Keywords are automatically loaded on next grievance registration
3. Keywords format: comma-separated, lowercase
   ```
   Example: "road, pothole, street, highway, transportation, vehicle"
   ```

---

## 📊 Database Schema Quick View

### Citizens Table
```sql
id (PK) | name | email (UNIQUE) | phoneNumber | address | district | city | createdAt | updatedAt
```

### Grievances Table
```sql
id (PK) | citizen_id (FK) | title | description | category | location | 
priority | status | assigned_department_id (FK) | attachment_path | 
routing_confidence | createdAt | updatedAt
```

### Departments Table
```sql
id (PK) | name (UNIQUE) | description | email | phoneNumber | keywords | active
```

### GrievanceStatusLogs Table
```sql
id (PK) | grievance_id (FK) | status | remarks | updatedBy | timestamp
```

---

## 🔍 Common Tasks

### Task: Add New Department
```java
// In DepartmentController or via API
POST /api/departments
{
  "name": "New Department",
  "description": "Description",
  "keywords": "keyword1, keyword2, keyword3",
  "email": "dept@email.com",
  "active": true
}
```

### Task: Check Grievance Status
```java
// In GrievanceController
GET /api/grievances/{grievanceId}/status-history
// Returns all status changes with timestamps
```

### Task: Get All Pending Grievances
```java
// In GrievanceController
GET /api/grievances/status/pending
// Returns all non-resolved/non-closed grievances
```

### Task: Reassign Grievance
```java
// Update to ASSIGNED and change department via service
PUT /api/grievances/update-status?grievanceId=1&status=ASSIGNED&remarks=Reassigned+to+new+dept
```

### Task: Custom Query Example
```java
// In CitizenRepository
@Query("SELECT g FROM Grievance g WHERE g.citizen.email = ?1 AND g.status = ?2")
List<Grievance> findByEmailAndStatus(String email, GrievanceStatus status);
```

---

## 🛠️ Development Tips

### Adding Logging
```java
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class MyService {
    public void doSomething() {
        log.info("Info message: {}", variable);
        log.error("Error message", exception);
    }
}
```

### Adding Validation
```java
@NotBlank(message = "Field is required")
@Email(message = "Must be valid email")
@Column(nullable = false)
private String email;
```

### Creating New Endpoint
```java
@RestController
@RequestMapping("/api/newresource")
@CrossOrigin(origins = "*")
public class NewController {
    
    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<NewDTO>> getById(@PathVariable Long id) {
        try {
            // Business logic here
            NewDTO data = new NewDTO();
            return ResponseEntity.ok(new APIResponse<>(true, "Success", data));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new APIResponse<>(false, "Error"));
        }
    }
}
```

### Adding Custom Exception
```java
@ExceptionHandler(CustomException.class)
public ResponseEntity<APIResponse<String>> handleCustom(CustomException ex) {
    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(new APIResponse<>(false, ex.getMessage(), ""));
}
```

---

## 📈 Performance Tips

### 1. Optimize Queries
```java
// Use JOIN FETCH for relationships
@Query("SELECT g FROM Grievance g JOIN FETCH g.citizen WHERE g.id = ?1")
Optional<Grievance> findByIdWithCitizen(Long id);
```

### 2. Pagination
```java
// Use Spring Data pagination
Page<Grievance> page = grievanceRepository.findAll(PageRequest.of(0, 10));
```

### 3. Caching (Future Enhancement)
```java
@Cacheable("departments")
public List<Department> getActiveDepartments() {
    return departmentRepository.findByActiveTrue();
}
```

---

## 🐛 Debugging

### Check Logs
```bash
# Follow application logs
tail -f logs/application.log
```

### Database Connection Test
```sql
-- Test MySQL connection
USE grievance_db;
SELECT * FROM citizens;
SELECT * FROM grievances;
SELECT * FROM departments;
```

### API Test with Postman
1. Import Postman collection (create from API_DOCUMENTATION.md)
2. Test endpoints in order
3. Check response format

### Enable SQL Logging
```properties
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

---

## 📦 Dependency Management

### Update Dependencies
```bash
# Check for updates
mvn versions:display-dependency-updates

# Update specific dependency
mvn versions:use-latest-versions
```

### Add New Dependency
```bash
# Add to pom.xml, then
mvn clean install
```

---

## 🔒 Security Notes

### Currently Implemented
- ✅ Input validation
- ✅ Email-based identification
- ✅ CORS enabled
- ✅ Exception handling

### Future Security Enhancements
- [ ] JWT Authentication
- [ ] Role-based access control (RBAC)
- [ ] Request rate limiting
- [ ] SQL injection prevention
- [ ] HTTPS/SSL
- [ ] Encryption for sensitive data

---

## 📞 Troubleshooting

### Issue: Database Connection Failed
```
Solution: Check MySQL is running
          Verify credentials in application.properties
          Ensure grievance_db exists
```

### Issue: Port 8080 Already in Use
```
Solution: Change port in application.properties
          OR kill process on port: lsof -i :8080 | kill -9 <PID>
```

### Issue: @Slf4j Annotation Not Working
```
Solution: Ensure Logback dependency is in pom.xml
          Run: mvn clean install
```

### Issue: CSV File Not Found
```
Solution: Ensure training_data.csv exists in src/main/resources/ml_data/
          Check file path in application.properties
          Run: mvn clean package
```

---

## 📚 Resources

- **README.md** - Project overview and setup
- **API_DOCUMENTATION.md** - Complete API reference
- **PROJECT_COMPLETION_CHECKLIST.md** - Implementation checklist
- **Spring Boot Docs** - https://spring.io/projects/spring-boot
- **JPA Documentation** - https://hibernate.org/orm/
- **MySQL Docs** - https://dev.mysql.com/doc/

---

## 🎯 Next Steps

1. ✅ **Setup**: Create database and configure credentials
2. ✅ **Build**: Run `mvn clean install`
3. ✅ **Run**: Start application with `mvn spring-boot:run`
4. ✅ **Test**: Create departments and test APIs
5. ✅ **Integrate**: Connect with frontend application
6. ✅ **Deploy**: Deploy to production server

---

**Last Updated**: February 14, 2026
**Status**: Complete & Ready for Use

