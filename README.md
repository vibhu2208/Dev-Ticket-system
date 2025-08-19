# 🎫 Flow Desk - Comprehensive Ticketing System

A feature-rich ticketing system built with Spring Boot 3, featuring role-based access control, file attachments, advanced search capabilities, and comprehensive API documentation.

## 🚀 Enhanced Features

### Core Functionality
- **User Management**: Registration, authentication with JWT tokens
- **Ticket Management**: Create, update, assign, delete, and track tickets
- **Comment System**: Add, edit, and delete comments on tickets
- **File Attachments**: Upload, download, and manage file attachments with security validation
- **Advanced Search**: Search tickets and users with multiple filters and pagination
- **Role-Based Access**: USER, SUPPORT_AGENT, and ADMIN roles with granular permissions
- **Email Notifications**: Automated notifications for ticket updates
- **Dashboard Analytics**: Comprehensive statistics and metrics

### User Roles & Permissions
- **USER**: Create and manage own tickets, add comments, upload attachments
- **SUPPORT_AGENT**: Manage assigned tickets, view customer tickets, update status
- **ADMIN**: Full system access, user management, ticket assignment, delete operations

### Technical Features
- RESTful API with comprehensive OpenAPI/Swagger documentation
- JWT-based authentication and authorization
- PostgreSQL database with JPA/Hibernate
- File upload/download with security validation and virus scanning
- Advanced pagination and sorting for all list endpoints
- Comprehensive error handling and validation
- CORS configuration for frontend integration
- Search APIs with role-based filtering

## Tech Stack

- Java 17
- Spring Boot 3.2.1
- Spring Security with JWT
- Spring Data JPA
- PostgreSQL
- OpenAPI/Swagger Documentation
- Maven
- Lombok

## Getting Started

### Prerequisites

- JDK 17
- PostgreSQL 12+
- Maven 3.8+

### Database Setup

```sql
CREATE DATABASE ticketing_system;
```

### Configuration

Update `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ticketing_system
    username: your_username
    password: your_password
  
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect

  mail:
    host: smtp.gmail.com
    port: 587
    username: your_email@gmail.com
    password: your_app_password
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true

app:
  jwt:
    secret: your_jwt_secret_key
    expiration: 86400000  # 24 hours
```

### Building and Running

```bash
# Clone the repository
git clone https://github.com/yourusername/ticketing-system.git

# Navigate to project directory
cd ticketing-system

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

## API Documentation

Access the Swagger UI at: http://localhost:8080/swagger-ui.html

### Core APIs

#### Authentication

```http
POST /api/auth/login
Content-Type: application/json

{
    "username": "string",
    "password": "string"
}
```

#### Tickets

1. Create Ticket
```http
POST /api/tickets
Authorization: Bearer {token}
Content-Type: application/json

{
    "subject": "Login Issue",
    "description": "Unable to login to the application",
    "priority": "HIGH"
}
```

2. Get Ticket
```http
GET /api/tickets/{id}
Authorization: Bearer {token}
```

#### Comments

```http
POST /api/tickets/{ticketId}/comments
Authorization: Bearer {token}
Content-Type: application/json

{
    "content": "Additional information about the issue"
}
```

## Data Models

### Ticket
```java
public class TicketResponse {
    private Long id;
    private String subject;
    private String description;
    private Priority priority;
    private TicketStatus status;
    private UserResponse createdBy;
    private UserResponse assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;
    private List<CommentResponse> comments;
    private Integer commentsCount;
    private Integer attachmentsCount;
}
```

### Enums

```java
enum Priority {
    LOW, MEDIUM, HIGH, URGENT
}

enum TicketStatus {
    OPEN, IN_PROGRESS, RESOLVED, CLOSED
}

enum Role {
    USER, SUPPORT_AGENT, ADMIN
}
```

## Security

- JWT-based authentication
- Role-based access control
- Password encryption using BCrypt
- Protected API endpoints
- CORS configuration

## Business Rules

1. **Ticket Creation**
   - Any authenticated user can create a ticket
   - Tickets are automatically assigned status "OPEN"
   - Email notifications are sent to support agents

2. **Ticket Assignment**
   - Only ADMIN and SUPPORT_AGENT can be assigned to tickets
   - Email notifications are sent on assignment

3. **Status Updates**
   - OPEN → IN_PROGRESS: When assigned to agent
   - IN_PROGRESS → RESOLVED: When issue is fixed
   - RESOLVED → CLOSED: When user confirms resolution
   - Automatic email notifications on status changes

4. **Comments**
   - All users can add comments to tickets
   - Email notifications sent to ticket participants

5. **Ratings**
   - Only ticket creator can add ratings
   - Only possible for RESOLVED tickets
   - Rating scale: 1-5 stars

## Dashboard Features

- Ticket statistics by status
- Average resolution time
- Agent performance metrics
- Ticket priority distribution
- Unassigned ticket count

## Error Handling

Standard error response format:
```json
{
    "timestamp": "2025-08-15T10:00:00",
    "status": 400,
    "error": "Bad Request",
    "message": "Error details",
    "path": "/api/endpoint"
}
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.