# Global Class Offering Booking System

A production-ready backend service for a global live-learning platform, built with Java, Spring Boot, and PostgreSQL. 

This system allows teachers to create class offerings and sessions in their local timezone, and allows parents to view and book these classes with all schedules seamlessly translated to their own local timezones.

##  Tech Stack
* **Language:** Java 17
* **Framework:** Spring Boot 3.2 (Web, Data JPA, Validation)
* **Database:** PostgreSQL 12+
* **Documentation:** Springdoc OpenAPI (Swagger UI)

##  Setup & Installation

### Prerequisites
* JDK 17+ installed
* PostgreSQL running locally on port `5432`
* Maven installed

### Steps to Run
1. Create a PostgreSQL database named `class_booking_db`.
2. Clone the repository and navigate to the root directory.
3. Update `src/main/resources/application.yml` with your database credentials.
4. Build the project: `mvn clean install -DskipTests`
5. Run the application: `mvn spring-boot:run`
6. Access the interactive API documentation at: `http://localhost:8080/api/swagger-ui.html`

*Note: The application is configured to drop and recreate the schema on startup, and automatically seeds the database with mock Teachers, Parents, and Offerings via `data.sql`.*

##  Core Engineering Decisions

### 1. Concurrency Handling (Race Conditions)
To handle simultaneous booking attempts and prevent a parent from double-booking identical time slots, the system uses **Pessimistic Write Locking** at the database level.
* **Mechanism:** When a parent attempts to book a class, the `ParentService` initiates a `@Transactional` boundary and executes `SELECT ... FOR UPDATE` on the parent's User record. 
* **Result:** If multiple requests arrive at the exact same millisecond for the same parent, PostgreSQL forces the transactions into a serial queue, safely rejecting overlapping requests without corrupting data.

### 2. Timezone Normalization
To handle a global user base, the backend strictly decouples database storage from API representation.
* **Storage:** All session times are converted to and stored exclusively in **UTC** using Java's `Instant` and PostgreSQL's timestamp logic.
* **API Layer:** When a user (Teacher or Parent) interacts with the system, the service layer dynamically translates the UTC `Instant` to an ISO-8601 string localized to that specific user's IANA timezone (e.g., `Asia/Tokyo`, `America/New_York`) using `ZonedDateTime`.

### 3. Database-Level Conflict Detection
Rather than pulling all of a parent's historical bookings into Java memory to check for time overlaps (which causes N+1 issues and memory bloat), overlap detection is handled via a highly optimized JPQL cross-join query using the logic: `(StartA < EndB) AND (EndA > StartB)`.
