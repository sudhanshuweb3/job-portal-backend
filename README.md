# Job Portal Backend

A production-ready Spring Boot application implementing a complete hiring workflow system with JWT authentication, role-based access control, and comprehensive job management features.

## Features

- ✅ **JWT Authentication** with access and refresh tokens
- ✅ **Role-Based Access Control** (CANDIDATE, RECRUITER, ADMIN)
- ✅ **Rich Candidate Profiles** with skills, work experience, education, and resume upload
- ✅ **Job Management** with posting, updating, and closing jobs
- ✅ **Application Lifecycle** (APPLIED → SHORTLISTED → INTERVIEW → OFFERED → REJECTED)
- ✅ **Advanced Job Search** with filters, pagination, and sorting
- ✅ **Global Exception Handling** and validation
- ✅ **Swagger API Documentation**
- ✅ **Docker & Docker Compose** for easy setup

## Tech Stack

- Spring Boot 3.2.1
- Spring Security 6 with JWT
- Spring Data JPA + Hibernate
- PostgreSQL 15 (via Docker)
- JWT (io.jsonwebtoken)
- OpenAPI 3 / Swagger UI
- Maven

## Prerequisites

- **Java 17+** ([Download](https://adoptium.net/))
- **Maven 3.6+** ([Download](https://maven.apache.org/download.cgi)) *OR use included Maven Wrapper*
- **Docker & Docker Compose** ([Download](https://www.docker.com/products/docker-desktop/))

## Quick Start

### 1. Start PostgreSQL Database

```bash
docker-compose up -d
```

This starts a PostgreSQL 15 container on port 5432.

### 2. Build and Run the Application

**Option A: With Maven Installed**
```bash
mvn spring-boot:run
```

**Option B: With Maven Wrapper (No Maven Installation Required)**
```bash
# Windows
mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

### 3. Access the Application

- **API Base URL**: `http://localhost:8080/api`
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **API Docs**: `http://localhost:8080/v3/api-docs`

## API Endpoints

### Authentication (`/api/auth`)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/register` | Register new user | No |
| POST | `/login` | Login and get tokens | No |
| POST | `/refresh` | Refresh access token | No |
| POST | `/logout` | Revoke refresh token | No |

### Candidate (`/api/candidate`)

| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| POST | `/profile` | Create profile | CANDIDATE |
| PUT | `/profile` | Update profile | CANDIDATE |
| GET | `/profile` | Get my profile | CANDIDATE |
| POST | `/resume` | Upload resume | CANDIDATE |
| POST | `/apply/{jobId}` | Apply to job | CANDIDATE |
| GET | `/applications` | Get my applications | CANDIDATE |

### Recruiter (`/api/recruiter`)

| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| POST | `/jobs` | Create job | RECRUITER |
| PUT | `/jobs/{id}` | Update job | RECRUITER |
| POST | `/jobs/{id}/close` | Close job | RECRUITER |
| GET | `/jobs` | Get my jobs | RECRUITER |
| GET | `/jobs/{jobId}/applications` | Get applications | RECRUITER |
| PUT | `/applications/{id}/status` | Update status | RECRUITER |

### Public Jobs (`/api/jobs`)

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/search` | Search jobs with filters | No |
| GET | `/{id}` | Get job details | No |

## Sample Requests

### 1. Register as Candidate

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "candidate@example.com",
    "password": "password123",
    "role": "CANDIDATE"
  }'
```

### 2. Register as Recruiter

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "recruiter@example.com",
    "password": "password123",
    "role": "RECRUITER"
  }'
```

### 3. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "candidate@example.com",
    "password": "password123"
  }'
```

### 4. Create Candidate Profile

```bash
curl -X POST http://localhost:8080/api/candidate/profile \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe",
    "phone": "1234567890",
    "location": "San Francisco, CA",
    "summary": "Experienced software engineer",
    "yearsOfExperience": 5,
    "skills": ["Java", "Spring Boot", "PostgreSQL"],
    "workExperiences": [{
      "company": "Tech Corp",
      "title": "Senior Developer",
      "startDate": "2020-01-01",
      "endDate": "2024-01-01",
      "description": "Developed microservices"
    }],
    "educations": [{
      "institution": "University of Technology",
      "degree": "Bachelor of Science",
      "field": "Computer Science",
      "graduationYear": 2019
    }]
  }'
```

### 5. Post a Job (Recruiter)

```bash
curl -X POST http://localhost:8080/api/recruiter/jobs \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Senior Backend Developer",
    "description": "We are looking for an experienced backend developer...",
    "location": "Remote",
    "salaryMin": 100000,
    "salaryMax": 150000,
    "experienceRequired": 5,
    "requiredSkills": ["Java", "Spring Boot", "Microservices"]
  }'
```

### 6. Search Jobs

```bash
curl "http://localhost:8080/api/jobs/search?skills=Java&location=Remote&page=0&size=10&sortBy=postedAt&direction=DESC"
```

### 7. Apply to Job

```bash
curl -X POST http://localhost:8080/api/candidate/apply/1 \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "coverLetter": "I am very interested in this position because..."
  }'
```

### 8. Update Application Status (Recruiter)

```bash
curl -X PUT http://localhost:8080/api/recruiter/applications/1/status \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "status": "SHORTLISTED"
  }'
```

## Job Search Filters

The `/api/jobs/search` endpoint supports the following filters:

- `skills` - Filter by skill name (partial match)
- `location` - Filter by location (partial match)
- `minSalary` - Minimum salary
- `maxSalary` - Maximum salary
- `minExperience` - Minimum years of experience
- `maxExperience` - Maximum years of experience
- `page` - Page number (default: 0)
- `size` - Page size (default: 20)
- `sortBy` - Sort field (default: postedAt)
- `direction` - Sort direction: ASC or DESC (default: DESC)

## Database Schema

The application automatically creates the following tables:

- `users` - User accounts with roles
- `candidate_profiles` - Candidate profile information
- `jobs` - Job postings
- `applications` - Job applications
- `skills` - Reusable skills
- `work_experience` - Candidate work history
- `education` - Candidate education
- `refresh_tokens` - JWT refresh tokens
- Junction tables for many-to-many relationships

## Configuration

Edit `src/main/resources/application.yml` to customize:

- Database connection
- JWT secret and token expiration
- File upload settings
- Server port
- Logging levels

## File Upload

- **Upload Directory**: `./uploads` (created automatically)
- **Allowed File Types**: PDF, DOC, DOCX
- **Max File Size**: 5MB

## Security

- Passwords are encrypted using BCrypt
- JWT tokens with HS512 algorithm
- Access token expires in 15 minutes
- Refresh token expires in 7 days
- Role-based endpoint protection
- CORS enabled for `/api/**`

## Stopping the Application

```bash
# Stop Spring Boot (Ctrl+C in terminal)

# Stop and remove Docker containers
docker-compose down

# Stop and remove containers + volumes (deletes database data)
docker-compose down -v
```

## Development

### Running Tests

```bash
mvn test
```

### Build JAR

```bash
mvn clean package
java -jar target/job-portal-backend-1.0.0.jar
```

## Troubleshooting

### Port Already in Use

If port 8080 or 5432 is already in use, change it in:
- `application.yml` (server port)
- `docker-compose.yml` (PostgreSQL port)

### Database Connection Failed

Ensure PostgreSQL container is running:
```bash
docker ps
```

If not running:
```bash
docker-compose up -d
```

Check logs:
```bash
docker logs jobportal-postgres
```

## Future Enhancements

- [ ] Email notifications
- [ ] Admin dashboard
- [ ] Cloud storage integration (S3, Azure Blob)
- [ ] Advanced analytics
- [ ] Interview scheduling
- [ ] Video resume support

## License

This project is created as a learning/portfolio project.
