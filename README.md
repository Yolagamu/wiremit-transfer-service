# Wiremit Transfer Service

A Java Spring Boot REST API for managing money transfers between customers and their recipients.

This project was developed as part of the Wiremit Graduate Trainee Engineering Practical Assessment. It demonstrates database design, REST API development, input validation, transfer fee calculation, automated testing, Docker containerisation, and continuous integration using GitHub Actions.

## 1. Technologies Used

- **Java 21** – application programming language.
- **Spring Boot** – REST API development.
- **PostgreSQL 17** – relational database.
- **Maven** – project build and dependency management.
- **JUnit 5** – automated testing.
- **Docker and Docker Compose** – application and database containerisation.
- **GitHub Actions** – automated testing through a CI workflow.

## 2. Project Features

The application supports the following functionality:

- Database tables for customers, recipients and transfers.
- A customer can have multiple recipients.
- A recipient must belong to the customer making the transfer.
- Transfer amounts must be between $10 and $1,000.
- A transfer fee of 3% is calculated, with a minimum fee of $2.
- Transfers are saved with an initial status of `PENDING`.
- Transfers can be retrieved using their ID.
- Only pending transfers can be cancelled.
- Customers can view their transfers, with an optional status filter.
- A health endpoint checks whether the application can connect to the database.

## 3. Database Design

The database is PostgreSQL and contains three tables:

### Customers

Stores customer information:

- `id` – unique customer identifier.
- `name` – customer's name.
- `email` – customer's unique email address.

### Recipients

Stores the recipients associated with customers:

- `id` – unique recipient identifier.
- `customer_id` – identifies the customer who owns the recipient.
- `name` – recipient's name.

A foreign key constraint ensures that a recipient belongs to an existing customer.

### Transfers

Stores transfer information:

- `id` – unique transfer identifier.
- `customer_id` – customer making the transfer.
- `recipient_id` – recipient receiving the transfer.
- `amount` – amount being sent.
- `fee` – calculated transfer fee.
- `total` – amount plus fee.
- `status` – current transfer status.
- `created_at` – date and time the transfer was created.

The database uses foreign keys, unique constraints and check constraints to protect data integrity. It also ensures that a transfer's recipient belongs to the same customer making the transfer.

### Transfer statuses

The application supports four statuses:

- `PENDING`
- `PAID`
- `FAILED`
- `CANCELLED`

### Sample database data

The `database/schema.sql` file creates the tables and inserts sample data consisting of:

- 3 customers.
- 4 recipients.
- 10 transfers with different statuses and creation dates.

The sample data is loaded automatically when the PostgreSQL Docker volume is first initialised.

## 4. Transfer Fee Calculation

The fee is calculated as 3% of the transfer amount, subject to a minimum fee of $2.

**Formula:**

`Fee = Maximum of (Amount × 0.03) or $2`

`Total = Amount + Fee`

The application uses `BigDecimal` for monetary calculations and rounds fees to two decimal places using `HALF_UP`.

### Fee calculation test cases

| Transfer amount | Expected fee |
|---:|---:|
| $10.00 | $2.00 |
| $50.00 | $2.00 |
| $66.67 | $2.00 |
| $100.00 | $3.00 |
| $1,000.00 | $30.00 |

Amounts below $10 or above $1,000 are rejected.

## 5. REST API Endpoints

The application runs on port `8080`.

Base URL: `http://localhost:8080`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/health` | Checks application and database connectivity. |
| POST | `/transfers` | Creates a new transfer. |
| GET | `/transfers/{id}` | Retrieves a transfer by its ID. |
| PATCH | `/transfers/{id}/cancel` | Cancels a pending transfer. |
| GET | `/customers/{id}/transfers` | Retrieves a customer's transfers. |

### A. Health check

**Request:**

`GET /health`

Checks whether the application is running and can connect to PostgreSQL.

A successful response:

```json
{
  "status": "UP",
  "database": "connected"
}
```

### B. Create a transfer

**Request:**

`POST /transfers`

Example request body:

```json
{
  "customerId": 1,
  "recipientId": 1,
  "amount": 100
}
```

The application checks that:

- The customer exists.
- The recipient exists and belongs to that customer.
- The transfer amount is between $10 and $1,000.

It then calculates the fee and total, saves the transfer with a `PENDING` status, and returns the created transfer with HTTP `201 Created`.

### C. Retrieve a transfer

**Request:**

`GET /transfers/{id}`

Retrieves a transfer using its ID.

If the transfer does not exist, the API returns HTTP `404 Not Found`.

### D. Cancel a transfer

**Request:**

`PATCH /transfers/{id}/cancel`

A transfer can only be cancelled when its current status is `PENDING`.

- A pending transfer can be changed to `CANCELLED`.
- A transfer that is not pending cannot be cancelled and returns HTTP `409 Conflict`.
- A transfer that does not exist returns HTTP `404 Not Found`.

### E. Retrieve customer transfers

**Request:**

`GET /customers/{id}/transfers`

Returns the transfers belonging to a customer, ordered from newest to oldest.

An optional status filter is supported.

Example:

`GET /customers/1/transfers?status=PENDING`

This returns only pending transfers for customer 1.

## 6. SQL Queries

The SQL queries are available in `database/queries.sql`.

Three queries are included:

1. **Pending transfers older than one hour:** Retrieves pending transfers together with the customer and recipient names.
2. **Monthly transfer totals:** Calculates monthly transfer amounts and fees per customer, ordered by transfer amount.
3. **Customers who have never sent a transfer:** Identifies customers who do not have any transfer records.

To execute the queries after starting the Docker containers, run:

```powershell
docker exec -it wiremit-postgres psql -U wiremit_user -d wiremit_db -f /docker-entrypoint-initdb.d/queries.sql
```

## 7. Running the Application with Docker

### Prerequisites

- Docker Desktop installed and running.
- Git installed if cloning the repository.

### Step 1: Clone the repository

```powershell
git clone https://github.com/Yolagamu/wiremit-transfer-service.git
```

### Step 2: Open the project folder

```powershell
cd wiremit-transfer-service
```

### Step 3: Configure environment variables

An `.env.example` file is provided as a template.

Copy it to `.env` and change the example database password before using the application in a real environment.

The `.env` file is excluded from Git to avoid committing environment-specific secrets.

### Step 4: Build and start the application

```powershell
docker compose up --build -d
```

Docker Compose starts:

- PostgreSQL 17 database.
- Spring Boot API.

The API waits for the database health check before starting.

### Step 5: Check the containers

```powershell
docker compose ps
```

Both services should be running.

### Step 6: Check the application

Open the following address in a browser:

`http://localhost:8080/health`

A successful response should show that the application is up and the database is connected.

### Stop the application

```powershell
docker compose down
```

This stops the containers while preserving the PostgreSQL data volume.

## 8. Running Automated Tests

The project includes automated tests for fee calculations and API functionality.

To run the tests on Windows using PowerShell:

```powershell
.\mvnw.cmd test
```

The tests cover:

- Transfer fee calculations for the required amounts.
- Rejection of amounts outside the allowed range.
- Successful transfer creation.
- Rejection of an invalid transfer amount.
- The health endpoint.
- Application context loading.

The completed local test run passed all 11 tests with zero failures.

## 9. Continuous Integration

A GitHub Actions workflow is configured at:

`.github/workflows/ci.yml`

The workflow runs automatically on pushes to the `main` branch and pull requests targeting `main`.

It:

1. Checks out the repository.
2. Sets up Java 21.
3. Starts a PostgreSQL 17 service.
4. Loads the database schema and sample data.
5. Runs the Maven automated tests.

This helps verify that the application tests pass when changes are pushed to GitHub.

## 10. Main Project Structure

```text
wiremit-transfer-service/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── database/
│   ├── schema.sql
│   └── queries.sql
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/wiremit/transfer/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── model/
│   │   │       ├── repository/
│   │   │       ├── service/
│   │   │       └── TransferServiceApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│       └── java/
│           └── com/wiremit/transfer/
│
├── .env.example
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## 11. Design Decisions and Possible Improvements

### Design decisions

- PostgreSQL was used to store customers, recipients and transfers in related tables.
- Foreign key constraints ensure that transfers reference valid customers and recipients.
- A composite foreign key ensures that a customer cannot create a transfer to another customer's recipient.
- `BigDecimal` was used for monetary values to avoid floating-point calculation inaccuracies.
- The fee calculation was separated into a dedicated class to make it easier to test.
- Docker Compose was used to start the API and database together.
- GitHub Actions was configured to run automated tests whenever code is pushed or a pull request is opened.

### Possible future improvements

- Add authentication and authorisation.
- Add pagination to customer transfer listings.
- Add more integration tests for cancellation, missing transfers and recipient ownership validation.
- Improve API error responses with consistent error messages.
- Add transaction concurrency handling to prevent conflicting transfer updates.
- Add API documentation using OpenAPI/Swagger.

## 12. Repository

GitHub: https://github.com/Yolagamu/wiremit-transfer-service

