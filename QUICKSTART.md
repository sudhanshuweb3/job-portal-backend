# Quick Start Guide

## Prerequisites Check

Before starting, ensure you have:

- [x] Docker Desktop installed and running
- [ ] Java 17+ installed ([Download from Adoptium](https://adoptium.net/))

## Start the Application (3 Steps)

### 1. Start Database
```bash
docker-compose up -d
```

### 2. Build and Run Application
```bash
# If you have Maven installed
mvn spring-boot:run

# If you DON'T have Maven (use wrapper)
mvnw.cmd spring-boot:run
```

### 3. Access Swagger UI
Open in browser: **http://localhost:8080/swagger-ui.html**

## First API Test

### 1. Register a Candidate
Click on `POST /api/auth/register` in Swagger UI, click "Try it out", and use:
```json
{
  "email": "candidate@test.com",
  "password": "password123",
  "role": "CANDIDATE"
}
```

### 2. Copy the Access Token
From the response, copy the `accessToken` value.

### 3. Authorize
Click the green "Authorize" button at the top, paste the token as `Bearer YOUR_TOKEN`, click "Authorize".

### 4. Create Profile
Go to `POST /api/candidate/profile`, try it with:
```json
{
  "fullName": "John Doe",
  "phone": "1234567890",
  "location": "San Francisco",
  "summary": "Software Engineer",
  "yearsOfExperience": 5,
  "skills": ["Java", "Spring Boot", "PostgreSQL"]
}
```

## Key Endpoints

- `POST /api/auth/register` - Create account
- `POST /api/auth/login` - Get JWT tokens
- `GET /api/jobs/search` - Browse jobs (no auth needed)
- `POST /api/candidate/apply/{jobId}` - Apply to job
- `POST /api/recruiter/jobs` - Post a job

## Stop Everything

```bash
# Stop Spring Boot: Ctrl+C in terminal
# Stop Docker: 
docker-compose down
```

## Need Help?

See full documentation in [README.md](README.md) or [walkthrough.md](C:\Users\Lenovo\.gemini\antigravity\brain\56b8e6a1-9664-4950-8765-315f9ea181b9\walkthrough.md)
