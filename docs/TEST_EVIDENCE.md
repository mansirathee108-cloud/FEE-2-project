# Test Evidence - Oakridge City Backend

## Overview

This document contains sample requests, responses, and curl commands for verifying all API endpoints.

## Test Environment

- **Server**: http://localhost:8081
- **Database**: oakridge_city (MariaDB)
- **Test Users**: mayor, police, restaurant, citizen (all password: WorldwidePersonality1)

---

## 1. Authentication Tests

### 1.1 Login - Mayor
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"mayor","password":"WorldwidePersonality1"}'
```

**Response (200):**
```json
{
  "success": true,
  "token": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "user": {
    "id": 1,
    "username": "mayor",
    "role": "MAYOR",
    "active": true
  }
}
```

### 1.2 Login - Police
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"police","password":"WorldwidePersonality1"}'
```

**Response (200):**
```json
{
  "success": true,
  "token": "b2c3d4e5-f6a7-8901-bcde-f23456789012",
  "user": {
    "id": 2,
    "username": "police",
    "role": "POLICE",
    "active": true
  }
}
```

### 1.3 Login - Restaurant
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"restaurant","password":"WorldwidePersonality1"}'
```

### 1.4 Login - Citizen
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"citizen","password":"WorldwidePersonality1"}'
```

### 1.5 Get Current User (Requires Token)
```bash
curl -X GET http://localhost:8081/api/auth/me \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

**Response (200):**
```json
{
  "success": true,
  "user": {
    "id": 1,
    "username": "mayor",
    "role": "MAYOR",
    "active": true
  }
}
```

### 1.6 Logout
```bash
curl -X POST http://localhost:8081/api/auth/logout \
  -H "Authorization: Bearer YOUR_TOKEN_HERE"
```

**Response (200):**
```json
{"success": true, "message": "Logged out successfully"}
```

### 1.7 Invalid Login
```bash
curl -X POST http://localhost:8081/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"mayor","password":"wrong"}'
```

**Response (401):**
```json
{"success": false, "error": "Invalid credentials"}
```

---

## 2. Submissions Tests

### 2.1 Create Submission (Citizen)
```bash
curl -X POST http://localhost:8081/api/submissions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer CITIZEN_TOKEN" \
  -d '{"source":"FIR Report","type":"Theft","text":"My bike was stolen from downtown"}'
```

**Response (201):**
```json
{
  "success": true,
  "submission": {
    "id": 5,
    "userId": 4,
    "source": "FIR Report",
    "type": "Theft",
    "text": "My bike was stolen from downtown",
    "status": "PENDING",
    "submittedAt": "2025-12-11T10:30:00"
  }
}
```

### 2.2 Get All Submissions (Mayor - sees all)
```bash
curl -X GET http://localhost:8081/api/submissions \
  -H "Authorization: Bearer MAYOR_TOKEN"
```

**Response (200):**
```json
{
  "success": true,
  "submissions": [
    {"id": 5, "source": "FIR Report", "type": "Theft", "text": "My bike was stolen...", "status": "PENDING", "submittedAt": "2025-12-11T10:30:00", "username": "citizen"},
    {"id": 4, "source": "Food Complaint", "type": "Hygiene", "text": "Found hair in food...", "status": "RESOLVED", "submittedAt": "2025-12-10T14:20:00", "username": "citizen"},
    ...
  ]
}
```

### 2.3 Get Submissions (Police - sees security only)
```bash
curl -X GET http://localhost:8081/api/submissions \
  -H "Authorization: Bearer POLICE_TOKEN"
```

**Response (200):** Only FIR Report, Anti-Bribery Report, Security submissions

### 2.4 Get Submissions (Restaurant - sees food only)
```bash
curl -X GET http://localhost:8081/api/submissions \
  -H "Authorization: Bearer RESTAURANT_TOKEN"
```

**Response (200):** Only Food Complaint submissions

### 2.5 Get Submissions (Citizen - sees own only)
```bash
curl -X GET http://localhost:8081/api/submissions \
  -H "Authorization: Bearer CITIZEN_TOKEN"
```

**Response (200):** Only submissions by citizen user

---

## 3. Feedback Tests

### 3.1 Create Feedback (Citizen)
```bash
curl -X POST http://localhost:8081/api/feedback \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer CITIZEN_TOKEN" \
  -d '{"restaurantName":"Tasty Bites","rating":5,"reviewText":"Excellent food!","isComplaint":false}'
```

**Response (201):**
```json
{
  "success": true,
  "feedback": {
    "id": 3,
    "userId": 4,
    "restaurantName": "Tasty Bites",
    "rating": 5,
    "reviewText": "Excellent food!",
    "isComplaint": false,
    "createdAt": "2025-12-11T11:00:00"
  }
}
```

### 3.2 Get All Feedback
```bash
curl -X GET http://localhost:8081/api/feedback \
  -H "Authorization: Bearer MAYOR_TOKEN"
```

**Response (200):**
```json
{
  "success": true,
  "feedback": [
    {"id": 3, "restaurantName": "Tasty Bites", "rating": 5, "reviewText": "Excellent food!", "isComplaint": false, "createdAt": "2025-12-11T11:00:00", "username": "citizen"},
    {"id": 2, "restaurantName": "Pizza Palace", "rating": 4, "reviewText": "Good pizza", "isComplaint": false, "createdAt": "2025-12-10T12:00:00", "username": "citizen"}
  ]
}
```

---

## 4. Appointments Tests

### 4.1 Create Appointment (Citizen)
```bash
curl -X POST http://localhost:8081/api/appointments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer CITIZEN_TOKEN" \
  -d '{"appointmentType":"Checkup","appointmentDate":"2025-12-20","notes":"Annual physical"}'
```

**Response (201):**
```json
{
  "success": true,
  "appointment": {
    "id": 3,
    "userId": 4,
    "appointmentType": "Checkup",
    "appointmentDate": "2025-12-20",
    "status": "BOOKED",
    "notes": "Annual physical",
    "createdAt": "2025-12-11T11:30:00"
  }
}
```

### 4.2 Get User Appointments
```bash
curl -X GET http://localhost:8081/api/appointments \
  -H "Authorization: Bearer CITIZEN_TOKEN"
```

### 4.3 Get Upcoming Appointments (All roles)
```bash
curl -X GET "http://localhost:8081/api/appointments/upcoming?limit=5" \
  -H "Authorization: Bearer MAYOR_TOKEN"
```

**Response (200):**
```json
{
  "success": true,
  "appointments": [
    {"id": 3, "userId": 4, "appointmentType": "Checkup", "appointmentDate": "2025-12-20", "status": "BOOKED", "notes": "Annual physical", "createdAt": "2025-12-11T11:30:00", "username": "citizen"}
  ]
}
```

---

## 5. Panic Mode Tests

### 5.1 Get Panic State (Mayor)
```bash
curl -X GET http://localhost:8081/api/panic \
  -H "Authorization: Bearer MAYOR_TOKEN"
```

**Response (200):**
```json
{
  "success": true,
  "panicState": {
    "panicActive": false,
    "updatedAt": "2025-12-11T10:00:00",
    "updatedBy": 1
  }
}
```

### 5.2 Activate Panic (Mayor)
```bash
curl -X POST http://localhost:8081/api/panic \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer MAYOR_TOKEN" \
  -d '{"panicActive":true}'
```

**Response (200):**
```json
{
  "success": true,
  "panicState": {
    "panicActive": true,
    "updatedAt": "2025-12-11T12:00:00",
    "updatedBy": 1
  }
}
```

### 5.3 Deactivate Panic (Police)
```bash
curl -X POST http://localhost:8081/api/panic \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer POLICE_TOKEN" \
  -d '{"panicActive":false}'
```

**Response (200):**
```json
{
  "success": true,
  "panicState": {
    "panicActive": false,
    "updatedAt": "2025-12-11T12:05:00",
    "updatedBy": 2
  }
}
```

### 5.4 Panic Denied for Citizen (403)
```bash
curl -X POST http://localhost:8081/api/panic \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer CITIZEN_TOKEN" \
  -d '{"panicActive":true}'
```

**Response (403):**
```json
{"success": false, "error": "Only MAYOR or POLICE can toggle panic mode"}
```

---

## 6. Statistics Tests

### 6.1 Dashboard Stats (Mayor only)
```bash
curl -X GET http://localhost:8081/api/stats/dashboard \
  -H "Authorization: Bearer MAYOR_TOKEN"
```

**Response (200):**
```json
{
  "success": true,
  "stats": {
    "totalUsers": 4,
    "pendingComplaints": 7,
    "firCount": 3,
    "briberyCount": 2,
    "foodComplaints": 1,
    "panicActive": false,
    "totalReviews": 5,
    "upcomingAppointments": 3
  }
}
```

### 6.2 Safety Index (Mayor, Police)
```bash
curl -X GET http://localhost:8081/api/stats/safety \
  -H "Authorization: Bearer POLICE_TOKEN"
```

**Response (200):**
```json
{
  "success": true,
  "stats": {
    "totalUsers": 88,
    "pendingComplaints": 1
  }
}
```
Note: `totalUsers` repurposed as safety score (88), `pendingComplaints` as status (1=Secure)

---

## 7. Reports Tests

### 7.1 Get All Reports (Polymorphic)
```bash
curl -X GET http://localhost:8081/api/reports \
  -H "Authorization: Bearer MAYOR_TOKEN"
```

**Response (200):**
```json
{
  "success": true,
  "reports": [
    {
      "type": "FIR Report",
      "id": 5,
      "userId": 4,
      "submittedAt": "2025-12-11T10:30:00",
      "text": "My bike was stolen from downtown",
      "crimeType": "Theft"
    },
    {
      "type": "Bribery Report",
      "id": 4,
      "userId": 4,
      "submittedAt": "2025-12-10T15:00:00",
      "text": "Officer asked for bribe",
      "amount": 5000.0
    },
    {
      "type": "Food Complaint",
      "id": 3,
      "userId": 4,
      "submittedAt": "2025-12-10T14:20:00",
      "text": "Found hair in food",
      "restaurantName": "Pizza Palace"
    }
  ]
}
```

---

## 8. Export/Import Tests

### 8.1 Export Submissions CSV (Mayor)
```bash
curl -X GET http://localhost:8081/api/export/submissions \
  -H "Authorization: Bearer MAYOR_TOKEN" \
  -o submissions.csv
```

**Response:** CSV file download

### 8.2 Export Feedback CSV
```bash
curl -X GET http://localhost:8081/api/export/feedback \
  -H "Authorization: Bearer MAYOR_TOKEN" \
  -o feedback.csv
```

### 8.3 Export Appointments CSV
```bash
curl -X GET http://localhost:8081/api/export/appointments \
  -H "Authorization: Bearer MAYOR_TOKEN" \
  -o appointments.csv
```

---

## 9. Error Cases

### 9.1 Missing Token (401)
```bash
curl -X GET http://localhost:8081/api/submissions
```

**Response (401):**
```json
{"success": false, "error": "Missing or invalid token"}
```

### 9.2 Invalid Token (401)
```bash
curl -X GET http://localhost:8081/api/submissions \
  -H "Authorization: Bearer invalid-token"
```

### 9.3 Missing Fields (400)
```bash
curl -X POST http://localhost:8081/api/submissions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer CITIZEN_TOKEN" \
  -d '{"source":"FIR Report"}'
```

**Response (400):**
```json
{"success": false, "error": "Field 'type' is required"}
```

### 9.4 CORS Preflight (OPTIONS)
```bash
curl -X OPTIONS http://localhost:8081/api/auth/login \
  -H "Origin: http://localhost:5173" \
  -H "Access-Control-Request-Method: POST" \
  -H "Access-Control-Request-Headers: Content-Type" \
  -v
```

**Response (204):** With CORS headers:
- Access-Control-Allow-Origin: http://localhost:5173
- Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS
- Access-Control-Allow-Headers: Content-Type, Authorization

---

## 10. Integration Test Results

Run the integration test suite:

```bash
cd /home/kaler/Documents/FEE\ Project/React\ Proj
java -cp ".:mariadb-java-client.jar:out" com.oakridge.IntegrationTest
```

**Expected Output:**
```
=== Starting Integration Tests ===

Test 1: Database Pool... PASSED
Test 2: UserDao... PASSED
Test 3: AuthService... PASSED
Test 4: SubmissionService... PASSED
Test 5: FeedbackService... PASSED
Test 6: AppointmentService... PASSED
Test 7: PanicService... PASSED
Test 8: StatsService... PASSED
Test 9: TokenManager... PASSED
Test 10: ExportService... PASSED
Test 11: Report Hierarchy... PASSED

=== Integration Tests PASSED ===
```

---

## 11. Manual Verification Checklist

- [ ] Login works for all 4 roles (mayor, police, restaurant, citizen)
- [ ] Submissions CRUD (create, read with role filtering)
- [ ] Role filtering works (MAYOR=all, POLICE=security, RESTAURANT=food, CITIZEN=own)
- [ ] Panic mode: MAYOR can activate/deactivate
- [ ] Panic mode: POLICE can activate/deactivate
- [ ] Panic mode: CITIZEN/RESTAURANT denied (403)
- [ ] Feedback CRUD (create, read all)
- [ ] Appointments CRUD (create, read user, read upcoming)
- [ ] Stats dashboard (MAYOR only)
- [ ] Safety index (MAYOR, POLICE)
- [ ] CSV export (submissions, feedback, appointments)
- [ ] Token auth on all protected endpoints
- [ ] CORS works from frontend (http://localhost:5173)

---

## 12. Frontend Integration

Start frontend:
```bash
cd /home/kaler/Documents/FEE\ Project/React\ Proj
npm run dev
```

Frontend runs on http://localhost:5173 and connects to backend at http://localhost:8081

Test all pages:
- **Login** - All 4 users
- **Main Page** - Submissions list (role-filtered)
- **Security Page** - Panic button (MAYOR/POLICE), FIR form, Anti-bribery form
- **Health Page** - Appointments
- **Food Page** - Feedback
- **Education/Jobs/Tourism** - Placeholder pages