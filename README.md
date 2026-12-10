# Wiremit Transfer Service

## About the Project

This is a Java Spring Boot application developed for the Wiremit Graduate Trainee Engineering Practical Assessment. It provides REST API endpoints for creating and managing customer money transfers.

The application uses PostgreSQL to store customer, recipient and transfer information. It validates transfer details, calculates transfer fees and controls which transfers can be cancelled.

## Technologies Used

- Java 21
- Spring Boot
- PostgreSQL 17
- Maven
- JUnit 5
- Docker and Docker Compose
- GitHub Actions

## What the Application Does

The application allows a customer to send money to a recipient registered under their account.

It checks that the customer exists and that the selected recipient belongs to that customer before creating a transfer.

Each transfer must be between $10 and $1,000. The transfer fee is 3% of the amount, with a minimum charge of $2. The total is calculated by adding the fee to the transfer amount.

New transfers are saved with a PENDING status. The application also supports retrieving transfers, cancelling pending transfers and viewing a customer's transfer history.

## Database

PostgreSQL is used to store the application data. The database contains three related tables:

- **Customers:** Stores customer names and email addresses. Each customer has a unique ID and email address.
- **Recipients:** Stores recipient names and the ID of the customer they belong to. A customer can have multiple recipients.
- **Transfers:** Stores the customer, recipient, amount, fee, total, status and creation date of each transfer.

The database uses primary keys, foreign keys and check constraints to protect the data. A transfer must reference a valid customer and a recipient belonging to that same customer.

The database supports four transfer statuses: PENDING, PAID, FAILED and CANCELLED.

The file `database/schema.sql` creates the tables and inserts sample records. It includes 3 customers, 4 recipients and 10 transfers with different statuses and creation dates.

## Transfer Fee Calculation

The fee calculation is handled separately in the FeeCalculator class.

The fee is calculated as 3% of the transfer amount. If 3% is less than $2, the minimum fee of $2 is charged.

The application uses Java BigDecimal for monetary calculations and rounds fees to two decimal places.

The required fee calculations were tested:

- $10 transfer: $2 fee
- $50 transfer: $2 fee
- $66.67 transfer: $2 fee
- $100 transfer: $3 fee
- $1,000 transfer: $30 fee

Amounts below $10 and above $1,000 are rejected.

## API Endpoints

The application runs on port 8080.

Base URL: http://localhost:8080

**1. Health Check**

GET /health

Checks whether the application is running and whether it can connect to PostgreSQL.

A successful response indicates that the application is UP and the database is connected.

**2. Create a Transfer**

POST /transfers

Creates a new transfer.

The request requires a customer ID, recipient ID and transfer amount.

The application validates the customer, checks recipient ownership, calculates the fee and total, and saves the transfer with a PENDING status.

A successful request returns HTTP 201 Created. Invalid transfer details return HTTP 400 Bad Request.

**3. Retrieve a Transfer**

GET /transfers/{id}

Retrieves a transfer using its ID. If the transfer cannot be found, the application returns HTTP 404 Not Found.

**4. Cancel a Transfer**

PATCH /transfers/{id}/cancel

Changes a transfer's status to CANCELLED if its current status is PENDING.

A transfer that is not pending cannot be cancelled and returns HTTP 409 Conflict. If the transfer does not exist, the application returns HTTP 404 Not Found.

**5. View Customer Transfers**

GET /customers/{id}/transfers

Retrieves the transfers belonging to a customer, with the newest transfers displayed first.

The endpoint also supports filtering by status. For example, `/customers/1/transfers?status=PENDING` retrieves pending transfers belonging to customer 1.

## SQL Queries

The file `database/queries.sql` contains the three SQL queries required for the practical assessment.

The first query retrieves pending transfers that are older than one hour, including the customer and recipient names.

The second query calculates monthly transfer amounts and fees for each customer and orders the results by transfer amount.

The third query identifies customers who have never made a transfer.

These queries can be executed against the PostgreSQL database after the Docker containers have started.

## Running the Application

### Requirements

- Docker Desktop
- Git, if cloning the repository

### 1. Clone the Repository

Clone the project from GitHub:

https://github.com/Yolagamu/wiremit-transfer-service

### 2. Open the Project

Open the cloned `wiremit-transfer-service` folder in a terminal.

### 3. Configure Environment Variables

The project includes an `.env.example` file showing the environment variables used for the database and application configuration.

Copy this file to `.env` and update the example password if you want to use a different database password.

The `.env` file is excluded from Git so that environment-specific passwords are not committed to the repository.

### 4. Start the Application

Run Docker Compose to build and start the application and PostgreSQL database.

The API waits for the database health check before starting.

### 5. Check the Application

Open http://localhost:8080/health in a browser.

The response should indicate that the application is running and connected to the database.

To check the running containers, use `docker compose ps`.

### 6. Stop the Application

Use `docker compose down` to stop the containers. This preserves the PostgreSQL data volume.

## Automated Tests

The project includes automated tests written using JUnit 5.

The tests cover the required fee calculation examples, invalid transfer amounts, successful transfer creation, the health endpoint and application context loading.

The fee calculator tests also check that amounts outside the permitted range are rejected.

The local test run completed successfully with 11 tests, zero failures and zero errors.

To run the tests on Windows, use the Maven Wrapper included in the project by running `.\mvnw.cmd test` from the project folder.

## GitHub Actions

The project includes a GitHub Actions workflow located at `.github/workflows/ci.yml`.

The workflow runs when code is pushed to the main branch or when a pull request targets the main branch.

It checks out the repository, sets up Java 21, starts a PostgreSQL 17 service, loads the database schema and sample data, and runs the Maven tests.

The workflow provides an automated way to check that the tests pass after code changes.

## Project Structure

The main project files are organised as follows:

- `.github/workflows/ci.yml` – GitHub Actions CI workflow.
- `database/schema.sql` – database tables, constraints and sample data.
- `database/queries.sql` – the three required SQL queries.
- `src/main/java/com/wiremit/transfer/controller/` – REST API controllers.
- `src/main/java/com/wiremit/transfer/dto/` – transfer request and response objects.
- `src/main/java/com/wiremit/transfer/model/` – transfer model.
- `src/main/java/com/wiremit/transfer/repository/` – database operations.
- `src/main/java/com/wiremit/transfer/service/` – transfer and fee calculation logic.
- `src/main/resources/application.properties` – application and database configuration.
- `src/test/` – automated tests.
- `Dockerfile` – instructions for building the API container.
- `docker-compose.yml` – configuration for starting the API and database.
- `.env.example` – example environment variables.
- `pom.xml` – Maven dependencies and project configuration.

## Design Decisions

I used PostgreSQL because the application has related customer, recipient and transfer records that need to maintain data consistency.

I used a composite foreign key to ensure that a customer can only transfer money to a recipient registered under their own account.

I separated fee calculation from the transfer service so that the calculation could be tested independently.

I used BigDecimal for monetary values to avoid inaccuracies associated with floating-point calculations.

Docker Compose allows the API and database to be started together without requiring PostgreSQL to be configured manually on another machine.

## Possible Future Improvements

The application could be extended with authentication and authorisation, pagination for transfer history, more integration tests, consistent error response formats, transaction concurrency handling and API documentation using Swagger.

## GitHub Repository

https://github.com/Yolagamu/wiremit-transfer-service