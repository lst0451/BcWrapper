# Spring Boot Business Central Wrapper

This project is a Spring Boot application that wraps Microsoft Business Central APIs.

## Prerequisites

- Java 21
- Maven
- A running instance of Business Central (Docker Sandbox or SaaS)
- Configured `application.yml` with valid Business Central credentials (`username`, `Web Service Access Key`, `Company ID`).

## API Usage

### Create Customer (POST /api/customer)

You can test the endpoint using `curl` or PowerShell.

#### Option 1: Using CURL (Bash / Standard Terminal)

```bash
curl -X POST http://localhost:8088/api/customer \
  -H "Content-Type: application/json" \
  -d '{
    "number": "TEST001",
    "displayName": "AI Test Company",
    "type": "Company",
    "addressLine1": "123 Tech Avenue",
    "city": "Silicon Valley"
  }'
```

#### Option 2: Using PowerShell (Windows)

You can use the native `Invoke-RestMethod` cmdlet:

```powershell
Invoke-RestMethod -Uri "http://localhost:8088/api/customer" `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"number": "TEST002", "displayName": "PowerShell Inc", "type": "Company", "addressLine1": "456 Future Blvd", "city": "New York"}'
```

OR use `curl` as a single-line command in PowerShell (to avoid multi-line parsing issues):

```powershell
curl -X POST http://localhost:8088/api/customer -H "Content-Type: application/json" -d '{"number": "TEST003", "displayName": "OneLine Corp", "type": "Company", "addressLine1": "789 Power St", "city": "Seattle"}'
```
