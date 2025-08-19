# Ticketing System API Testing Guide

## Table of Contents
1. [Authentication Workflow](#authentication-workflow)
2. [Ticket Management Workflow](#ticket-management-workflow)
3. [Comments and Attachments Workflow](#comments-and-attachments-workflow)
4. [Rating Workflow](#rating-workflow)
5. [Dashboard Workflow](#dashboard-workflow)
6. [Admin Operations](#admin-operations)

## Authentication Workflow

### 1. Create User (Admin Only)
http
POST /api/users
Authorization: Bearer {admin_token}
Content-Type: application/json

Request:
{
"username": "testuser",
"password": "Test@123",
"email": "testuser@example.com",
"fullName": "Test User",
"role": "USER"
}

Response (201 Created):
{
"status": "success",
"message": "User created successfully",
"data": {
"id": 1,
"username": "testuser",
"email": "testuser@example.com",
"fullName": "Test User",
"role": "USER"
}
}


### 2. Get Current User
http
GET /api/auth/me
Authorization: Bearer {token}

Response (200 OK):
{
"id": 1,
"username": "testuser",
"email": "testuser@example.com",
"fullName": "Test User",
"role": "USER",
"isActive": true
}


### 3. Login
http
POST /api/auth/login
Content-Type: application/json

Request:
{
"username": "testuser",
"password": "Test@123"
}

Response (200 OK):
{
"token": "eyJhbGciOiJIUzI1NiJ9...",
"type": "Bearer",
"expiresIn": 86400000
}


## Ticket Management Workflow

### 1. Create Ticket (as User)
http
POST /api/tickets
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
"subject": "Cannot access email",
"description": "Getting error when trying to access company email",
"priority": "HIGH"
}

Response (201 Created):
{
"status": "success",
"data": {
"id": 1,
"subject": "Cannot access email",
"description": "Getting error when trying to access company email",
"priority": "HIGH",
"status": "OPEN",
"createdBy": {
"id": 1,
"username": "testuser",
"email": "testuser@example.com",
"fullName": "Test User"
},
"assignedTo": null,
"createdAt": "2025-08-15T10:00:00",
"updatedAt": "2025-08-15T10:00:00",
"resolvedAt": null,
"closedAt": null,
"comments": [],
"commentsCount": 0,
"attachmentsCount": 0
}
}


### 2. List My Tickets (as User)
http
GET /api/tickets/my?status=OPEN&priority=HIGH&page=0&size=10
Authorization: Bearer {token}

Response (200 OK):
{
"content": [
{
"id": 1,
"subject": "Cannot access email",
"description": "Getting error when trying to access company email",
"priority": "HIGH",
"status": "OPEN",
"createdBy": {...},
"assignedTo": null,
"createdAt": "2025-08-15T10:00:00",
"updatedAt": "2025-08-15T10:00:00"
}
],
"totalElements": 1,
"totalPages": 1,
"size": 10,
"number": 0
}


### 3. Assign Ticket (as Support Agent)
http
PUT /api/tickets/1/assign
Authorization: Bearer {agent_token}
Content-Type: application/json

Request:
{
"assigneeId": 2
}

Response (200 OK):
{
"status": "success",
"data": {
"id": 1,
"status": "IN_PROGRESS",
"assignedTo": {
"id": 2,
"username": "agent1",
"email": "agent1@example.com",
"fullName": "Support Agent"
}
}
}


### 4. Get Ticket Details
http
GET /api/tickets/{id}
Authorization: Bearer {token}

Response (200 OK):
{
"status": "success",
"data": {
"id": 1,
"subject": "Cannot access email",
"description": "Getting error when trying to access company email",
"priority": "HIGH",
"status": "IN_PROGRESS",
"createdBy": {
"id": 1,
"username": "testuser",
"email": "testuser@example.com",
"fullName": "Test User"
},
"assignedTo": {
"id": 2,
"username": "agent1",
"email": "agent1@example.com",
"fullName": "Support Agent"
},
"createdAt": "2025-08-15T10:00:00",
"updatedAt": "2025-08-15T10:30:00",
"resolvedAt": null,
"closedAt": null,
"comments": [],
"commentsCount": 0,
"attachmentsCount": 0
}
}


### 5. Update Ticket Status
http
PUT /api/tickets/{id}/status
Authorization: Bearer {agent_token}
Content-Type: application/json

Request:
{
"status": "RESOLVED"
}

Response (200 OK):
{
"status": "success",
"data": {
"id": 1,
"status": "RESOLVED",
"resolvedAt": "2025-08-15T11:30:00"
}
}


### 6. Delete Ticket
http
DELETE /api/tickets/{id}
Authorization: Bearer {admin_token}

Response (200 OK):
{
"status": "success",
"message": "Ticket deleted successfully"
}


## Comments and Attachments Workflow

### 1. List Comments
http
GET /api/tickets/{ticketId}/comments
Authorization: Bearer {token}

Response (200 OK):
{
"content": [
{
"id": 1,
"content": "Error code is 404 when trying to access",
"createdBy": {
"id": 1,
"username": "testuser"
},
"createdAt": "2025-08-15T10:15:00",
"updatedAt": "2025-08-15T10:15:00"
}
],
"totalElements": 1,
"totalPages": 1,
"size": 10,
"number": 0
}


### 2. Add Comment
http
POST /api/tickets/{ticketId}/comments
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
"content": "Error code is 404 when trying to access"
}

Response (201 Created):
{
"id": 1,
"content": "Error code is 404 when trying to access",
"createdBy": {
"id": 1,
"username": "testuser"
},
"createdAt": "2025-08-15T10:15:00"
}


### 3. Update Comment
http
PUT /api/tickets/{ticketId}/comments/{id}
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
"content": "Updated: Error code is 404 when trying to access"
}

Response (200 OK):
{
"id": 1,
"content": "Updated: Error code is 404 when trying to access",
"createdBy": {
"id": 1,
"username": "testuser"
},
"createdAt": "2025-08-15T10:15:00",
"updatedAt": "2025-08-15T10:20:00"
}


### 4. Delete Comment
http
DELETE /api/tickets/{ticketId}/comments/{id}
Authorization: Bearer {token}

Response (200 OK):
{
"status": "success",
"message": "Comment deleted successfully"
}


### 2. List Attachments
http
GET /api/tickets/{ticketId}/attachments
Authorization: Bearer {token}

Response (200 OK):
{
"content": [
{
"id": 1,
"fileName": "error_screenshot.png",
"fileType": "image/png",
"fileSize": 52428,
"uploadedBy": {
"id": 1,
"username": "testuser"
},
"uploadedAt": "2025-08-15T10:20:00"
}
],
"totalElements": 1,
"totalPages": 1,
"size": 10,
"number": 0
}


### 3. Upload Attachment
http
POST /api/tickets/{ticketId}/attachments
Authorization: Bearer {token}
Content-Type: multipart/form-data

Request:
- file: (binary)

Response (201 Created):
{
"id": 1,
"fileName": "error_screenshot.png",
"fileType": "image/png",
"fileSize": 52428,
"uploadedBy": {
"id": 1,
"username": "testuser"
},
"uploadedAt": "2025-08-15T10:20:00"
}


### 4. Download Attachment
http
GET /api/tickets/{ticketId}/attachments/{id}/download
Authorization: Bearer {token}

Response:
Binary file content with appropriate Content-Type header


### 5. Delete Attachment
http
DELETE /api/tickets/{ticketId}/attachments/{id}
Authorization: Bearer {token}

Response (200 OK):
{
"status": "success",
"message": "Attachment deleted successfully"
}


## Rating Workflow

### 1. Get Ticket Rating
http
GET /api/tickets/{ticketId}/ratings
Authorization: Bearer {token}

Response (200 OK):
{
"id": 1,
"rating": 5,
"feedback": "Issue was resolved quickly",
"createdAt": "2025-08-15T12:00:00",
"ticketId": 1,
"ratedBy": {
"id": 1,
"username": "testuser"
}
}


### 2. Rate Resolved Ticket
http
POST /api/tickets/{ticketId}/ratings
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
"rating": 5,
"feedback": "Issue was resolved quickly"
}

Response (201 Created):
{
"id": 1,
"rating": 5,
"feedback": "Issue was resolved quickly",
"createdAt": "2025-08-15T12:00:00",
"ticketId": 1,
"ratedBy": {
"id": 1,
"username": "testuser"
}
}


### 3. Update Rating
http
PUT /api/tickets/{ticketId}/ratings/{id}
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
"rating": 4,
"feedback": "Updated: Issue was resolved well but took some time"
}

Response (200 OK):
{
"id": 1,
"rating": 4,
"feedback": "Updated: Issue was resolved well but took some time",
"updatedAt": "2025-08-15T13:00:00",
"ticketId": 1,
"ratedBy": {
"id": 1,
"username": "testuser"
}
}


## Dashboard Workflow

### 1. Get Dashboard Statistics (as Admin)
http
GET /api/dashboard/stats
Authorization: Bearer {admin_token}

Response (200 OK):
{
"myTickets": {
"OPEN": 5,
"IN_PROGRESS": 3,
"RESOLVED": 10,
"CLOSED": 20
},
"assignedTickets": {
"OPEN": 8,
"IN_PROGRESS": 4,
"RESOLVED": 15
},
"totalTickets": {
"OPEN": 25,
"IN_PROGRESS": 15,
"RESOLVED": 45,
"CLOSED": 100
},
"totalUsers": {
"active": 50,
"inactive": 5,
"byRole": {
"USER": 30,
"SUPPORT_AGENT": 15,
"ADMIN": 5
}
},
"unassignedTickets": 12,
"averageResolutionTime": 48.5,
"ticketsByPriority": {
"LOW": 20,
"MEDIUM": 35,
"HIGH": 15,
"URGENT": 5
}
}


### 2. Search Tickets
http
GET /api/search/tickets?query=email&status=OPEN&priority=HIGH&page=0&size=10
Authorization: Bearer {token}

Response (200 OK):
{
"content": [
{
"id": 1,
"subject": "Cannot access email",
"status": "OPEN",
"priority": "HIGH",
"createdAt": "2025-08-15T10:00:00"
}
],
"totalElements": 1,
"totalPages": 1,
"size": 10,
"number": 0
}


## Admin Operations

### 1. List All Users
http
GET /api/users?role=SUPPORT_AGENT&page=0&size=10
Authorization: Bearer {admin_token}

Response (200 OK):
{
"content": [
{
"id": 2,
"username": "agent1",
"email": "agent1@example.com",
"fullName": "Support Agent",
"role": "SUPPORT_AGENT",
"isActive": true
}
],
"totalElements": 1,
"totalPages": 1,
"size": 10,
"number": 0
}


### 2. Get User Details
http
GET /api/users/{id}
Authorization: Bearer {admin_token}

Response (200 OK):
{
"id": 2,
"username": "agent1",
"email": "agent1@example.com",
"fullName": "Support Agent",
"role": "SUPPORT_AGENT",
"isActive": true,
"createdAt": "2025-08-15T10:00:00"
}


### 3. Update User Profile
http
PUT /api/users/{id}
Authorization: Bearer {admin_token}
Content-Type: application/json

Request:
{
"email": "agent1.updated@example.com",
"fullName": "Updated Support Agent Name",
"password": "NewPassword123" // Optional
}

Response (200 OK):
{
"status": "success",
"message": "User updated successfully",
"data": {
"id": 2,
"username": "agent1",
"email": "agent1.updated@example.com",
"fullName": "Updated Support Agent Name",
"role": "SUPPORT_AGENT"
}
}


### 4. Update User Status
http
PUT /api/users/{id}/status
Authorization: Bearer {admin_token}
Content-Type: application/json

Request:
{
"isActive": false
}

Response (200 OK):
{
"status": "success",
"message": "User status updated successfully"
}


## Common Error Responses

### 1. Validation Error
json
{
"timestamp": "2025-08-15T10:00:00",
"status": 400,
"error": "Bad Request",
"message": "Validation failed",
"errors": [
{
"field": "subject",
"message": "Subject is required"
}
],
"path": "/api/tickets"
}


### 2. Authentication Error
json
{
"timestamp": "2025-08-15T10:00:00",
"status": 401,
"error": "Unauthorized",
"message": "Invalid credentials",
"path": "/api/auth/login"
}


### 3. Authorization Error
json
{
"timestamp": "2025-08-15T10:00:00",
"status": 403,
"error": "Forbidden",
"message": "Access denied",
"path": "/api/users"
}


### 4. Resource Not Found
json
{
"timestamp": "2025-08-15T10:00:00",
"status": 404,
"error": "Not Found",
"message": "Ticket not found with id: 1",
"path": "/api/tickets/1"
}


## Complete Testing Workflow

1. *Initial Setup*
   bash
   # Login as admin
   curl -X POST http://localhost:8080/api/auth/login -d '{
   "username": "admin",
   "password": "Admin@123"
   }'


2. *User Management*
   bash
   # Create support agent
   curl -X POST http://localhost:8080/api/users -H "Authorization: Bearer {admin_token}" -d '{
   "username": "agent1",
   "password": "Agent@123",
   "email": "agent1@example.com",
   "fullName": "Support Agent 1",
   "role": "SUPPORT_AGENT"
   }'

   # Create regular user
   curl -X POST http://localhost:8080/api/users -H "Authorization: Bearer {admin_token}" -d '{
   "username": "user1",
   "password": "User@123",
   "email": "user1@example.com",
   "fullName": "Regular User",
   "role": "USER"
   }'


3. *Ticket Lifecycle*
   bash
   # Create ticket
   curl -X POST http://localhost:8080/api/tickets -H "Authorization: Bearer {user_token}" -d '{
   "subject": "Test Ticket",
   "description": "Test Description",
   "priority": "HIGH"
   }'

   # Assign ticket
   curl -X PUT http://localhost:8080/api/tickets/1/assign -H "Authorization: Bearer {agent_token}" -d '{
   "assigneeId": 2
   }'

   # Add comment
   curl -X POST http://localhost:8080/api/tickets/1/comments -H "Authorization: Bearer {agent_token}" -d '{
   "content": "Working on it"
   }'

   # Resolve ticket
   curl -X PUT http://localhost:8080/api/tickets/1/status -H "Authorization: Bearer {agent_token}" -d '{
   "status": "RESOLVED"
   }'

   # Rate ticket
   curl -X POST http://localhost:8080/api/tickets/1/ratings -H "Authorization: Bearer {user_token}" -d '{
   "rating": 5,
   "feedback": "Great service"
   }'


4. *Dashboard Monitoring*
   bash
   # Get statistics
   curl -X GET http://localhost:8080/api/dashboard/stats -H "Authorization: Bearer {admin_token}"
   