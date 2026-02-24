# Car Rental Availability and Pricing System

This is a fullstack application built with Java (Spring Boot) and Next.js, designed to calculate car availability and estimated pricing based on datasets that may contain dirty or inconsistent data.

## Quick Start (Docker)

The easiest way to run the entire system is using Docker Compose.

1.  **Clone the repository**:
    ```bash
    git clone <https://github.com/ryannesso/uteg-car-rental>
    cd uteg-task
    ```

2.  **Run with Docker Compose**:
    ```bash
    docker-compose up --build
    ```

3.  **Access the applications**:
    *   **Frontend**: http://localhost:3000/
    *   **Backend API**: http://localhost:8080/api/v1/availability
    *   **Swagger UI (API Docs)**: http://localhost:8080/swagger-ui.html

---

## Tech Stack

-   **Backend**: Java 21, Spring Boot 3.x, Maven, JUnit 5, Mockito, Jackson, SLF4J/Lombok.
-   **Frontend**: Next.js 14 (App Router), TypeScript, Tailwind CSS, Fetch API.
-   **DevOps**: Docker, Docker Compose (Multi-stage builds).

---

## Key Features

-   **Robust Data Parsing**: Handles missing dates, invalid pricing, and unknown statuses without system crashes.
-   **Optimized Performance**: Uses a Map-based grouping strategy (O(M) complexity) for fast availability lookups.
-   **Standardized API Errors**: Global exception handling returns consistent JSON error responses via RestControllerAdvice.
-   **Interactive Documentation**: Integrated Swagger UI for real-time API testing and documentation.
-   **Unit Tested**: Core business logic, including overlap checks and conflict counting, is covered by JUnit tests.

---

## Running Tests (Backend)

If you have Java 21 installed locally and want to run the unit tests:

# From the root directory
`./mvnw test`
The tests cover:
-   **Hard Conflicts**: Confirmed or Picked Up reservations blocking car availability.
-   **Soft Conflicts**: Unknown statuses increasing conflict counts without blocking the car.
-   **Data Conflicts**: Handling malformed dates or logical errors in reservation intervals.
-   **Boundary Conditions**: Verifying the half-open interval [from, to) logic.

---

## Project Structure

-   **/src/main/java**: Backend source code including Controllers, Services, Repositories, and DTOs.
-   **/src/test/java**: Backend unit tests for business logic verification.
-   **/frontend**: Next.js 14 frontend application.
-   **/src/main/resources/data**: Raw JSON datasets used as the data source.
-   **DECISIONS.md**: Detailed documentation on architectural decisions, performance optimizations, and data handling strategies.

## ScreenShots
![](screenshots/img.png)
![](screenshots/Screenshot%202026-02-24%20at%2022-10-10%20Create%20Next%20App.png)
![](screenshots/Screenshot%202026-02-24%20at%2022-10-22%20Create%20Next%20App.png)
![](screenshots/Screenshot%202026-02-24%20at%2022-10-33%20Create%20Next%20App.png)
![](screenshots/Screenshot%202026-02-24%20at%2022-10-44%20Swagger%20UI.png)