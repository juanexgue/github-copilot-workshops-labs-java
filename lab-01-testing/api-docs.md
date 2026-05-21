# Employee REST API Documentation

## Base URL
```
http://localhost:8080/api/employees
```

---

## Endpoints

### 1. Get All Employees

**Endpoint:** `GET /api/employees`

**Description:** Retrieve a list of all employees in the system.

**Request:**
```bash
curl -X GET http://localhost:8080/api/employees \
  -H "Content-Type: application/json"
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "John",
    "surname": "Doe",
    "email": "john.doe@example.com"
  },
  {
    "id": 2,
    "name": "Jane",
    "surname": "Smith",
    "email": "jane.smith@example.com"
  }
]
```

---

### 2. Get Employee by ID

**Endpoint:** `GET /api/employees/{id}`

**Description:** Retrieve a specific employee by their ID.

**Path Parameters:**
- `id` (Long): The employee ID

**Request:**
```bash
curl -X GET http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json"
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John",
  "surname": "Doe",
  "email": "john.doe@example.com"
}
```

**Response (404 Not Found):**
```json
null
```

---

### 3. Get Employee by Email

**Endpoint:** `GET /api/employees/email/{email}`

**Description:** Retrieve a specific employee by their email address.

**Path Parameters:**
- `email` (String): The employee email address

**Request:**
```bash
curl -X GET http://localhost:8080/api/employees/email/john.doe@example.com \
  -H "Content-Type: application/json"
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John",
  "surname": "Doe",
  "email": "john.doe@example.com"
}
```

**Response (404 Not Found):**
```json
null
```

**Special Characters Support:**
```bash
# Email with special characters
curl -X GET http://localhost:8080/api/employees/email/jane+test@example.com \
  -H "Content-Type: application/json"
```

**Response (200 OK):**
```json
{
  "id": 2,
  "name": "Jane",
  "surname": "Smith",
  "email": "jane+test@example.com"
}
```

---

### 4. Create Employee

**Endpoint:** `POST /api/employees`

**Description:** Create a new employee in the system.

**Request Body:**
```json
{
  "name": "Michael",
  "surname": "Johnson",
  "email": "michael.johnson@example.com"
}
```

**Request:**
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Michael",
    "surname": "Johnson",
    "email": "michael.johnson@example.com"
  }'
```

**Response (201 Created):**
```json
{
  "id": 3,
  "name": "Michael",
  "surname": "Johnson",
  "email": "michael.johnson@example.com"
}
```

---

### 5. Update Employee

**Endpoint:** `PUT /api/employees/{id}`

**Description:** Update an existing employee's information.

**Path Parameters:**
- `id` (Long): The employee ID

**Request Body:**
```json
{
  "name": "John",
  "surname": "Smith",
  "email": "john.smith@example.com"
}
```

**Request:**
```bash
curl -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John",
    "surname": "Smith",
    "email": "john.smith@example.com"
  }'
```

**Response (200 OK):**
```json
{
  "id": 1,
  "name": "John",
  "surname": "Smith",
  "email": "john.smith@example.com"
}
```

**Response (404 Not Found):**
```json
null
```

---

### 6. Delete Employee

**Endpoint:** `DELETE /api/employees/{id}`

**Description:** Delete an employee from the system.

**Path Parameters:**
- `id` (Long): The employee ID

**Request:**
```bash
curl -X DELETE http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json"
```

**Response (204 No Content):**
```
(empty response body)
```

---

## Employee Model

```json
{
  "id": "Long (auto-generated)",
  "name": "String",
  "surname": "String",
  "email": "String"
}
```

---

## Error Handling

- **404 Not Found:** Returned when an employee ID or email does not exist (GET, PUT operations return `null`)
- **400 Bad Request:** Returned when the request body is invalid
- **500 Internal Server Error:** Server-side errors

---

## Logging

All requests and responses are logged with the following format:
- **Request:** `Entrada: [HTTP_METHOD] /api/employees[/{id}|/email/{email}]`
- **Response:** `Salida: [response_object]`

**Example Log Output:**
```
Entrada: GET /api/employees/email/john.doe@example.com
Salida: Employee(id=1, name=John, surname=Doe, email=john.doe@example.com)
```

---

## Quick Reference

| Method | Endpoint | Purpose | Status |
|--------|----------|---------|--------|
| GET | `/api/employees` | Get all employees | 200 |
| GET | `/api/employees/{id}` | Get by ID | 200/404 |
| GET | `/api/employees/email/{email}` | Get by email | 200/404 |
| POST | `/api/employees` | Create employee | 201 |
| PUT | `/api/employees/{id}` | Update employee | 200/404 |
| DELETE | `/api/employees/{id}` | Delete employee | 200 |