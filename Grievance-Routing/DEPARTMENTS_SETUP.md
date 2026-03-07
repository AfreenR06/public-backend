# Sample Departments Configuration

This file contains sample JSON payloads for creating the default departments in the system.
Copy and paste these into your API client (Postman, cURL, etc.) to create the departments.

## 1. Road and Transportation Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Road and Transportation",
  "description": "Handles all road-related grievances including potholes, street damage, traffic issues, and transportation infrastructure",
  "email": "road.transport@municipality.gov",
  "phoneNumber": "0123456789",
  "keywords": "road, pothole, street, highway, transportation, vehicle, traffic, pavement, sidewalk, bridge",
  "active": true
}
```

## 2. Water and Sanitation Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Water and Sanitation",
  "description": "Manages water supply issues, sewage problems, drainage systems, and water quality",
  "email": "water.sanitation@municipality.gov",
  "phoneNumber": "0123456790",
  "keywords": "water, pipe, sewage, sanitation, drainage, tap, contaminated, supply, leakage, overflow",
  "active": true
}
```

## 3. Sanitation and Waste Management Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Sanitation and Waste Management",
  "description": "Handles garbage collection, street cleaning, waste management, and sanitation services",
  "email": "sanitation.waste@municipality.gov",
  "phoneNumber": "0123456791",
  "keywords": "garbage, waste, collection, cleaning, litter, sweeping, refuse, dump, trash, dirty",
  "active": true
}
```

## 4. Urban Development and Planning Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Urban Development and Planning",
  "description": "Oversees unauthorized construction, encroachment, urban planning, and illegal structures",
  "email": "urban.development@municipality.gov",
  "phoneNumber": "0123456792",
  "keywords": "construction, encroachment, shop, park, unauthorized, illegal, building, structure, development, planning",
  "active": true
}
```

## 5. Education Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Education",
  "description": "Manages school-related grievances including infrastructure, education quality, and student services",
  "email": "education@municipality.gov",
  "phoneNumber": "0123456793",
  "keywords": "school, teacher, education, building, roof, damage, meal, lesson, student, curriculum, facility",
  "active": true
}
```

## 6. Power and Electricity Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Power and Electricity",
  "description": "Handles electricity supply issues, power outages, and electrical infrastructure",
  "email": "power.electricity@municipality.gov",
  "phoneNumber": "0123456794",
  "keywords": "electricity, power, light, outage, wire, pole, bulb, transformer, substation, voltage",
  "active": true
}
```

## 7. Law and Order Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Law and Order",
  "description": "Manages public safety, law enforcement, and complaint investigation",
  "email": "law.order@municipality.gov",
  "phoneNumber": "0123456795",
  "keywords": "police, crime, theft, complaint, harassment, illegal, violence, security, assault, robbery",
  "active": true
}
```

## 8. Health and Public Health Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Health and Public Health",
  "description": "Oversees health services, hospital facilities, disease prevention, and public health",
  "email": "health.public@municipality.gov",
  "phoneNumber": "0123456796",
  "keywords": "health, hospital, medicine, disease, malaria, health center, clinic, doctor, patient, medical",
  "active": true
}
```

## 9. Environmental Protection Department

```json
POST http://localhost:8080/api/departments

{
  "name": "Environmental Protection",
  "description": "Handles environmental issues, pollution control, tree protection, and green initiatives",
  "email": "environment.protection@municipality.gov",
  "phoneNumber": "0123456797",
  "keywords": "tree, pollution, air, environment, waste, green, forest, ecology, contamination, conservation",
  "active": true
}
```

## 10. General Administration (Default)

```json
POST http://localhost:8080/api/departments

{
  "name": "General Administration",
  "description": "Default department for grievances that don't match specific categories",
  "email": "general.admin@municipality.gov",
  "phoneNumber": "0123456798",
  "keywords": "general, miscellaneous, other, unknown, administration, query, information, request",
  "active": true
}
```

---

## 🚀 Setup Instructions

### Using cURL (Linux/Mac/Windows PowerShell)

```bash
# 1. Create Road and Transportation Department
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Road and Transportation",
    "description": "Handles all road-related grievances",
    "email": "road.transport@municipality.gov",
    "phoneNumber": "0123456789",
    "keywords": "road, pothole, street, highway, transportation, vehicle, traffic",
    "active": true
  }'

# 2. Create Water and Sanitation Department
curl -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Water and Sanitation",
    "description": "Manages water supply and sanitation",
    "email": "water.sanitation@municipality.gov",
    "phoneNumber": "0123456790",
    "keywords": "water, pipe, sewage, sanitation, drainage, tap, contaminated",
    "active": true
  }'

# ... and so on for other departments
```

### Using Postman

1. Open Postman
2. Create new request
3. Set method to `POST`
4. Set URL to `http://localhost:8080/api/departments`
5. Go to Headers tab, add:
   - Key: `Content-Type`
   - Value: `application/json`
6. Go to Body tab, select `raw` and `JSON`
7. Copy one of the department JSON payloads above
8. Click Send
9. You should get a 201 Created response

### Using Insomnia

1. Create new POST request
2. Set URL to `http://localhost:8080/api/departments`
3. Set header `Content-Type: application/json`
4. Paste JSON body from above
5. Send request

---

## 📝 Sample Citizen Registration

Before registering grievances, create some test citizens:

```json
POST http://localhost:8080/api/citizens/register

{
  "name": "John Doe",
  "email": "john.doe@example.com",
  "phoneNumber": "9876543210",
  "address": "123 Main Street",
  "district": "Downtown District",
  "city": "New York"
}
```

Additional Citizens:

```json
{
  "name": "Jane Smith",
  "email": "jane.smith@example.com",
  "phoneNumber": "9876543211",
  "address": "456 Oak Avenue",
  "district": "North District",
  "city": "Boston"
}

{
  "name": "Robert Johnson",
  "email": "robert.johnson@example.com",
  "phoneNumber": "9876543212",
  "address": "789 Pine Road",
  "district": "East District",
  "city": "Chicago"
}
```

---

## 📝 Sample Grievance Registration (Auto-Routed)

Once you have citizens and departments, create test grievances:

### Example 1: Road Issue
```json
POST http://localhost:8080/api/grievances/register

{
  "citizenEmail": "john.doe@example.com",
  "title": "Pothole on Main Street",
  "description": "There is a large pothole on Main Street near the junction causing vehicle damage and creating a hazard for cyclists and pedestrians",
  "category": "Infrastructure",
  "location": "Main Street, Downtown",
  "priority": "HIGH"
}
```
**Expected Routing**: Road and Transportation Department (Confidence: ~0.95)

### Example 2: Water Issue
```json
{
  "citizenEmail": "jane.smith@example.com",
  "title": "Water pipe burst in residential area",
  "description": "Main water pipe has burst on Oak Avenue, causing loss of water supply to the entire residential block for the past 2 days",
  "category": "Utilities",
  "location": "Oak Avenue, North District",
  "priority": "HIGH"
}
```
**Expected Routing**: Water and Sanitation Department (Confidence: ~0.85)

### Example 3: Garbage Collection
```json
{
  "citizenEmail": "robert.johnson@example.com",
  "title": "Garbage collection not done for a week",
  "description": "Waste collection has not been done for a week in this area, causing unhygienic conditions and pest problems",
  "category": "Sanitation",
  "location": "Pine Road, East District",
  "priority": "MEDIUM"
}
```
**Expected Routing**: Sanitation and Waste Management Department (Confidence: ~0.80)

### Example 4: School Issue
```json
{
  "citizenEmail": "john.doe@example.com",
  "title": "School building has damaged roof",
  "description": "The roof of the primary school is leaking during rainfall, affecting classroom operations and student safety",
  "category": "Education",
  "location": "downtown Primary School",
  "priority": "HIGH"
}
```
**Expected Routing**: Education Department (Confidence: ~0.90)

### Example 5: Electricity Issue
```json
{
  "citizenEmail": "jane.smith@example.com",
  "title": "Electricity outage for 5 days",
  "description": "Power supply has not been restored for 5 days in the North District despite multiple complaints",
  "category": "Utilities",
  "location": "North District",
  "priority": "HIGH"
}
```
**Expected Routing**: Power and Electricity Department (Confidence: ~0.85)

---

## ✅ Verification Checklist

After setup, verify everything works:

```bash
# 1. Check if app is running
curl http://localhost:8080/api/departments

# 2. Verify departments were created
curl http://localhost:8080/api/departments | jq .

# 3. Register a citizen
curl -X POST http://localhost:8080/api/citizens/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "phoneNumber": "1234567890"
  }'

# 4. Register a grievance
curl -X POST http://localhost:8080/api/grievances/register \
  -H "Content-Type: application/json" \
  -d '{
    "citizenEmail": "test@example.com",
    "title": "Test grievance",
    "description": "This is a test",
    "priority": "MEDIUM"
  }'

# 5. Get grievances by citizen
curl "http://localhost:8080/api/grievances/by-user/test@example.com" | jq .

# 6. Get grievances by department
curl http://localhost:8080/api/grievances/by-department/1 | jq .
```

---

## 🎯 Next Steps

1. **Setup Departments**: Create all departments using the JSON payloads above
2. **Create Citizens**: Register test citizens
3. **Submit Grievances**: Register test grievances
4. **Verify Routing**: Check if grievances are routed correctly
5. **Update Status**: Test the status update endpoint
6. **Check History**: View grievance status history
7. **Integration**: Connect with frontend application

---

**Last Updated**: February 14, 2026
**Status**: Ready for Use

