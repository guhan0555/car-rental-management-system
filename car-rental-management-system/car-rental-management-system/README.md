# Car Rental Management System

REST API backend for a car rental company, built with Spring Boot. Beyond basic CRUD it handles the
business logic that real rental systems need: double-booking prevention, dynamic pricing, late penalties,
maintenance tracking and role-based security.

## Features
- JWT authentication with **ADMIN / STAFF / CUSTOMER** roles
- Availability search by date range and car category
- Overlap-safe booking using a **pessimistic row lock** inside a transaction
- Dynamic pricing: weekend +20%, peak season (15 Dec - 5 Jan) +30%, 7+ days -10%, 30+ days -20%
- Refundable deposit (2 days rent) and late-return penalty (1.5x daily rate per late day)
- Automatic maintenance flag after 5000 km (return check + nightly scheduled job)
- Soft delete for cars (status `RETIRED`) so booking history stays valid
- Global error handling (400 / 401 / 404 / 409 JSON responses), Swagger UI, JUnit + Mockito tests

## Tech Stack
Java 17, Spring Boot 3, Spring Security 6, Spring Data JPA (Hibernate), MySQL 8, JWT (JJWT), Lombok,
springdoc-openapi, JUnit 5, Mockito, Maven

## Architecture
```
Client -> Controller -> Service -> Repository -> MySQL
              |            |
             DTOs     business rules (pricing, overlap check, maintenance)
```

## Database (ER summary)
```
app_user (1) ----< booking >---- (1) car
```
| Table | Key columns |
|-------|-------------|
| car | id, brand, model, registration_number (unique), category, price_per_day, status, odometer_km, last_service_km |
| app_user | id, name, email (unique), password (BCrypt), role |
| booking | id, car_id, customer_id, start_date, end_date, actual_return_date, status, total_price, penalty, deposit_amount |

## How to run
1. Install **JDK 17**, **Maven** and **MySQL 8**.
2. Set environment variables (or edit `application.properties` locally, never commit real secrets):
   - `DB_USERNAME` (default `root`), `DB_PASSWORD` (default `root`)
   - `JWT_SECRET` (at least 32 characters)
3. Run:
   ```bash
   mvn spring-boot:run
   ```
4. Open Swagger UI: http://localhost:8080/swagger-ui/index.html
5. Default admin (created on first start): `admin@carrental.com` / `Admin@123`. Change it after first login.

Run tests:
```bash
mvn test
```

## API overview
| Method | Endpoint | Access | Purpose |
|--------|----------|--------|---------|
| POST | /api/auth/register | Public | Create a CUSTOMER account |
| POST | /api/auth/login | Public | Get a JWT token |
| GET | /api/cars | Logged-in | List all cars |
| GET | /api/cars/available?start=&end=&category= | Logged-in | Cars free for the dates |
| POST | /api/cars | ADMIN | Add a car |
| PUT | /api/cars/{id} | ADMIN | Update a car |
| DELETE | /api/cars/{id} | ADMIN | Retire a car (soft delete) |
| PUT | /api/cars/{id}/service-done | ADMIN | Mark service completed |
| POST | /api/bookings | Logged-in | Book a car |
| GET | /api/bookings/my | Logged-in | My bookings |
| PUT | /api/bookings/{id}/return | ADMIN, STAFF | Process return, penalty, maintenance flag |
| PUT | /api/bookings/{id}/cancel | Booking owner | Cancel before start date |

Send the token as: `Authorization: Bearer <token>`

See [`API_SAMPLES.md`](API_SAMPLES.md) for ready-to-use request bodies.

## Key design decisions
- **Overlap condition:** two date ranges clash when `start1 <= end2 AND start2 <= end1` (dates inclusive).
- **Race conditions:** `PESSIMISTIC_WRITE` lock on the car row so two simultaneous requests cannot both book it.
- **Money:** `BigDecimal` with explicit scale and `RoundingMode.HALF_UP`, never `double`.
- **Security:** BCrypt password hashing, stateless JWT, public registration always creates CUSTOMER.
- **DTOs:** booking responses never expose the user entity (no password hash leaks).

## Screenshots
_Add: Swagger UI, successful booking in Postman, 409 conflict response, green `mvn test` run._

## Future improvements
Docker + docker-compose, GitHub Actions CI, pagination, revenue reports, email confirmations,
admin endpoint to create STAFF users, Testcontainers integration tests, React frontend.
