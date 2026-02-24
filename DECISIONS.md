# DECISIONS.md - Car Rental Availability & Pricing

## 1. Data Problems Found & Solutions

The provided datasets contained several "dirty" data issues, which were handled to ensure system stability:

*   **Missing or Invalid Dates:** Some reservations had `null` dates, malformed strings, or logical errors (e.g., `to <= from`).
    *   **Solution:** Implemented a `parseDate` utility in the repository layer that returns `null` instead of throwing exceptions. In the business logic, these cases are explicitly treated as **DATA conflicts**. They increment the conflict counter but do not block car availability, ensuring the application remains robust even with corrupted history.
*   **Missing or Invalid Pricing:** Some cars lacked the `pricePerDay` field or had values <= 0.
    *   **Solution:** Implemented explicit validation checks. If the price is invalid or missing, `estimatedPrice` is set to `null` and a **warning is logged** via SLF4J. This prevents incorrect financial calculations while still allowing the user to see the car's availability.
*   **Unknown or Missing Statuses:** Some reservations had unrecognized or empty status fields.
    *   **Solution:** Created a safe Enum mapper for `ReservationStatus`. Any unrecognized value is safely mapped to `UNKNOWN`. These are treated as **SOFT conflicts**—they are reported to the user as warnings but do not make the car unavailable.

## 2. Architectural Decisions

*   **Separation of Concerns (SRP):** I decoupled the data-access logic from the business logic by extracting JSON loading into a separate `CarRentalRepository`. This ensures that `AvailabilityService` stays focused on the business rules and is easier to unit test via mocking.
*   **Performance Optimization ($O(M)$):** Instead of a nested loop that filters all reservations for every car (which would result in $O(N \times M)$ complexity), I implemented a **Map-based grouping strategy**. Reservations are pre-grouped by `carId` in a single pass ($O(M)$), making the availability check significantly faster for large datasets.
*   **Global Error Handling:** Implemented a `@RestControllerAdvice` (GlobalExceptionHandler) to ensure that all API errors (e.g., invalid date ranges or missing parameters) return a consistent, structured JSON format (`ApiError`) rather than plain text or internal stack traces.
*   **Half-Open Intervals:** The logic strictly follows the `[from, to)` rule. I ensured that a car is considered **available** on the same day a previous reservation ends (i.e., `res.to == query.from` is not a conflict).
*   **Dockerization:** Provided a `docker-compose.yaml` and multi-stage `Dockerfile`s for both Backend and Frontend. This ensures the entire environment can be spun up with a single command.

## 3. Production Readiness (Future Improvements)

*   **Externalized Configuration:** While file paths are currently handled via `ClassPathResource`, in a production environment, I would move these to `application.properties` or environment variables using Spring's `@Value` or `@ConfigurationProperties`. This would allow switching between different data sources (e.g., dev/prod) without rebuilding the code.
*   **Secret Management & Security:** I would strictly avoid keeping any sensitive data (API keys, credentials) in the source code. Instead, I would use **Secret Managers** (like HashiCorp Vault or AWS Secrets Manager) to prevent sensitive keys from being committed to Git.
*   **Database Integration:** Replace JSON files with a relational database (e.g., PostgreSQL). I would use **GiST indexes** and the `daterange` type to perform overlap checks directly at the database level for maximum performance.
*   **Caching:** Integrate **Redis** to cache availability results for frequently queried date ranges.
*   **Monitoring & Observability:** Enable **Spring Boot Actuator** and export metrics to Prometheus/Grafana to track request latency and system health.
*   **Enhanced Null-Safety with `Optional`:** For a larger production codebase, I would adopt `java.util.Optional` in the Service and Domain layers to clearly signal nullable fields and reduce the risk of `NullPointerException`.
*   **Event-Driven Architecture (Kafka/RabbitMQ):** To handle high-load updates, I would integrate a message broker to process events like `ReservationCreated` or `CarStatusChanged` asynchronously, ensuring loose coupling between microservices.