# E-Bookstore Backend Capstone

A bookstore backend designed and built with **IBM Bob**, an agentic AI development tool. Bob read the wireframes, then produced the requirements, architecture, database design, REST API and working Spring Boot code. This README shows how that process worked and where each result is.

---

## 1. Project Overview

The bookstore lets a customer browse books, add them to a cart, check out, pay and see an order confirmation.

The repository holds two levels of work:

| Level | What it is | Where |
|-------|-----------|-------|
| **Simplified design** | A small, focused design for the core purchase journey: five entities, 11 endpoints, no login. | [`Architecture.md`](Architecture.md), [`DatabaseDesign.md`](DatabaseDesign.md), [`ApiDesign.md`](ApiDesign.md), [`SampleCode.md`](SampleCode.md) |
| **Full implementation** | A larger Spring Boot application with login (JWT), gift points, recommendations, order cancellation, a web front end and tests. | [`backend/`](backend/), [`frontend/`](frontend/), [`database/`](database/), [`docs/`](docs/) |

The two are separate. The code in `backend/` is the larger version and does not implement `ApiDesign.md`. `SampleCode.md` is the code for `ApiDesign.md`, and it is built and tested as [`simple-bookstore/`](simple-bookstore/).

---

## 2. Business Flow

```mermaid
flowchart LR
    A[Browse catalogue] --> B[View book details]
    B --> C[Add to cart]
    C --> D[View cart]
    D --> E[Checkout: delivery address]
    E --> F[Payment]
    F -->|approved| G[Order confirmation]
    F -->|declined| F
```

| Step | What happens |
|------|--------------|
| Browse | Filter books by category or brand, or search by title or author. |
| Details | Open one book to see its description, price and stock. |
| Cart | Add, change or remove books. Adding a book already in the cart raises its quantity. |
| Checkout | Enter a delivery address. The system checks the cart and stock, then creates a `PENDING` order. |
| Payment | Pay by credit or debit card. A decline keeps the order `PENDING` so the user can retry. |
| Confirmation | A successful payment marks the order `CONFIRMED`, reduces stock and closes the cart. |

---

## 3. AI-Assisted Development Process

Each stage used the previous stage's output as input.

```mermaid
flowchart LR
    W[Wireframes] --> R[Requirements] --> A[Architecture] --> D[Database design] --> P[REST API] --> S[Spring Boot code] --> T[Run and test]
```

| Stage | What Bob did | Result |
|-------|--------------|--------|
| Analyze wireframes | Read the six wireframe images: architecture overview, catalogue, product page, payment and purchase, payment screen, confirmation. | Journey and screens identified |
| Requirements | Turned the screens into numbered functional requirements and a user journey. | [`Architecture.md`](Architecture.md) |
| Architecture | Chose one Spring Boot application with controller, service and repository layers, one database and a mock payment gateway. | [`Architecture.md`](Architecture.md) |
| Database design | Designed five entities with keys, constraints and relationships, and checked the SQL on H2. | [`DatabaseDesign.md`](DatabaseDesign.md) |
| REST API | Defined 11 endpoints with request bodies, response bodies and status codes. | [`ApiDesign.md`](ApiDesign.md) |
| Code | Generated entities, repositories, services and controllers, compiled them and ran the full journey against a live server. | [`SampleCode.md`](SampleCode.md) |

**Bob worked as an agent, not only a code suggester.** It read project files, ran commands, edited files, called the live API and checked the results. In this project it:

- Installed Java 17, Maven and Git when they were missing, and changed plan when Maven was not available through winget.
- Built the project and ran the tests (7 of 7 passed).
- Tested the running server and found two bugs the unit tests missed: seeded users could not log in because of a wrong password hash, and registration failed because new IDs clashed with seeded IDs. Bob fixed both, retested and pushed the fix.
- Compiled the sample code and ran the complete purchase journey, including a declined payment followed by a successful retry.
- Prepared the Git repository, scanned it for secrets and pushed it.

The developer made the decisions: what to install, which scope to keep, and signing in to GitHub personally, so no credentials were shared.

The full development log is in [`docs/STEP_BY_STEP_GUIDE.md`](docs/STEP_BY_STEP_GUIDE.md).

---

## 4. Generated Artifacts

### Simplified design

| File | Contents |
|------|----------|
| [`Architecture.md`](Architecture.md) | 18 functional requirements, user journey, layered backend architecture, assumptions |
| [`DatabaseDesign.md`](DatabaseDesign.md) | Product, Cart, CartItem, Order and Payment tables, keys, relationships, SQL |
| [`ApiDesign.md`](ApiDesign.md) | 11 REST endpoints with request and response bodies, status codes, examples |
| [`SampleCode.md`](SampleCode.md) | Package structure and tested Spring Boot code for entities, repositories, services and controllers |

### Full implementation

| Path | Contents |
|------|----------|
| [`backend/`](backend/) | Spring Boot 3.2 application with JWT login, gift points, recommendations, 48-hour cancellation and tests |
| [`frontend/`](frontend/) | Single-page web front end. Opens on its own with built-in sample data. |
| [`database/`](database/) | PostgreSQL schema and seed scripts |
| [`docs/`](docs/) | Full architecture, OpenAPI specification, Postman/Insomnia collection and step-by-step guide |

---

## 5. Technology Stack

| Area | Technology |
|------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.0 (Web, Data JPA, Validation) |
| Database | H2 in memory for development, PostgreSQL for deployment |
| Build | Maven |
| API format | REST, JSON, OpenAPI 3.0 |
| Front end | HTML, CSS, JavaScript |
| AI tool | IBM Bob (Agent mode) |

---

## Quick Start

**Prerequisites:** Java 17 or later and Maven 3.8 or later.

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

| URL | What it is |
|-----|-----------|
| http://localhost:8080 | The web application |
| http://localhost:8080/swagger-ui.html | Interactive API documentation |
| http://localhost:8080/h2-console | Database console. JDBC URL `jdbc:h2:mem:ebookstoredb`, user `sa`, empty password. |

Seeded login: `john.doe@example.com` / `Password123!`

To run the simplified version, use [`simple-bookstore/`](simple-bookstore/), which is built from the code in [`SampleCode.md`](SampleCode.md) (see section "Design Traceability" below):

```powershell
cd simple-bookstore
mvn -DskipTests package
java -jar target/bookstore-1.0.0.jar --server.port=8081      # runs beside backend/ on port 8081
```

To preview the front end alone, open [`frontend/index.html`](frontend/index.html) in a browser.

---

## Test Evidence and Working Demo

The application in `backend/` was built, started and tested on 2026-12-17 (Java 17.0.21, Maven 3.9.9). Full results are in [`docs/API_TEST_REPORT.md`](docs/API_TEST_REPORT.md), and the raw output is in [`docs/API_TEST_RESULTS.txt`](docs/API_TEST_RESULTS.txt).

| Check | Result |
|-------|--------|
| `mvn test` (unit and MockMvc) | 7 run, 0 failures. `BUILD SUCCESS` |
| End-to-end API tests, [`docs/api-tests.ps1`](docs/api-tests.ps1) | **40 of 40 passed** against the running server |
| Journey covered | Browse, filter, search, details, register, login, cart, address, checkout with gift points, order history, 48-hour cancellation with refund, Buy It Again |
| Known issues found | 2, listed in the report and in the Known gaps table below |

To repeat the demo:

```powershell
cd backend
mvn spring-boot:run                                       # terminal 1
powershell -ExecutionPolicy Bypass -File docs/api-tests.ps1   # terminal 2, from the repository root
```

The 40 tests include failure cases such as unknown IDs (404), invalid input (400), a wrong password (401), too much stock (400) and cancelling twice (400). They also check the arithmetic: a 50-point redemption gives a 5.00 discount, and the order total is (subtotal − discount) + 8% tax. Stock is checked to fall after an order and rise after a cancellation.

---

## Design Traceability: the Documents Match the Running App

The reviewer asked that the API design and database design match the application. For the simplified design this is checked by running the app and comparing it with the documents. Full results: [`docs/DESIGN_TRACEABILITY.md`](docs/DESIGN_TRACEABILITY.md). Raw output: [`simple-bookstore/TRACEABILITY_RESULTS.txt`](simple-bookstore/TRACEABILITY_RESULTS.txt).

| Link in the chain | Evidence |
|-------------------|----------|
| [`DatabaseDesign.md`](DatabaseDesign.md), [`ApiDesign.md`](ApiDesign.md) to [`SampleCode.md`](SampleCode.md) | The code implements the documents |
| `SampleCode.md` to [`simple-bookstore/`](simple-bookstore/) | [`extract-from-samplecode.ps1`](simple-bookstore/extract-from-samplecode.ps1) copies every code block into a Maven project. No code is typed by hand. `mvn package` gives `BUILD SUCCESS`. |
| `simple-bookstore/` to the running app | Starts on port 8081 and serves the 5 sample books |
| Running app compared with the documents | [`traceability-tests.ps1`](simple-bookstore/traceability-tests.ps1): **81 of 81 checks passed** |

| What was compared | Result |
|-------------------|--------|
| Database: 5 tables, every column and type, 5 primary keys, 4 foreign keys with `CASCADE` or `RESTRICT`, 5 unique rules, 3 CHECK rules | Match |
| Database behaviour: defaults, refused bad data, cascade and restrict (16 checks on temporary rows) | Match |
| API: all 11 endpoints in `ApiDesign.md` were called, and no other endpoint was used | Match |
| API: the 7 JSON objects have exactly the documented fields | Match |
| API: status codes 400, 402, 404 and 409 in the documented `{status, message}` format; the full purchase journey including a declined payment and a retry | Match |

The first run scored 59 of 71. It found 5 real defects in the sample code, which were fixed in `SampleCode.md` (missing CHECK constraints, missing database defaults, a missing cascade delete, a too-short description column, and a server error on a payment with missing fields). Details are in the traceability report.

The two apps are different: `backend/` is the larger version (10 tables, about 20 endpoints, login) and `simple-bookstore/` is the version that matches the documents (5 tables, 11 endpoints, no login). The 40 tests above cover `backend/`. The 81 checks cover `simple-bookstore/`.

---

## 6. Objective

The capstone shows that an agentic AI tool can carry a backend project from wireframes to tested code. The goals were to:

1. Turn wireframes into clear, numbered requirements.
2. Design a simple, layered backend and a small relational model.
3. Define a consistent REST API from that model.
4. Generate Spring Boot code that compiles and works.
5. Show Bob's agent behaviour in practice: reading, running, testing, finding bugs and fixing them.
6. Keep every stage documented so a reviewer can follow the path from wireframe to running code.

---

## 7. Best Practices Followed

Each practice below is in the code or documents in this repository. The last table lists what is not done yet.

### Design and architecture

| Practice | How it was applied |
|----------|--------------------|
| Layered architecture | Controller, service and repository layers. Controllers handle HTTP only, services hold business rules, repositories handle data access. See [`Architecture.md`](Architecture.md). |
| Design before code | Each stage used the previous stage's output: wireframes, requirements, architecture, database, API, then code. |
| Smallest scope that fits | The simplified design has only the 11 endpoints the journey needs. [`ApiDesign.md`](ApiDesign.md) section 10 explains what was left out and why. |
| Traceability | [`ApiDesign.md`](ApiDesign.md) section 9 maps every endpoint to a wireframe step. |

### Database

| Practice | How it was applied |
|----------|--------------------|
| Constraints in the database | `UNIQUE` on ISBN, order number, one order per cart and one payment per order. `CHECK (price >= 0)`, `CHECK (stock_quantity >= 0)` and `CHECK (quantity >= 1)`. See [`DatabaseDesign.md`](DatabaseDesign.md). |
| Exact money values | Amounts are `DECIMAL(10,2)` in SQL and `BigDecimal` in Java, never `double`. |
| Price snapshot | `CartItem.unit_price` copies the price when a book is added, so later price changes do not alter a cart or its order. |
| Foreign keys | Every relationship has a `REFERENCES` clause. Cart lines are removed with their cart (`ON DELETE CASCADE`). |
| Calculated values not stored | `lineTotal` and `totalAmount` are calculated, so they cannot go out of step with the lines. |
| Lazy loading | Entity relationships use `FetchType.LAZY` to avoid loading data that is not needed. |
| Schema in version control | Tables and seed data are in SQL scripts (`schema.sql`, `data.sql`, `database/`). Hibernate does not change the schema (`ddl-auto=none`). |
| Same SQL on two databases | H2 runs in PostgreSQL mode, so development and deployment use the same schema. |

### API design

| Practice | How it was applied |
|----------|--------------------|
| REST conventions | Nouns in the paths, HTTP verbs for actions, and `201` for created resources. |
| Meaningful status codes | `400` bad input, `402` payment declined, `404` not found, `409` conflict. See [`ApiDesign.md`](ApiDesign.md) section 8. |
| One error format | Every failure returns `{ "status": ..., "message": ... }`, produced by a single `@RestControllerAdvice` class. |
| Input validation | Request objects use `@NotNull`, `@NotBlank` and `@Min`, and controllers use `@Valid`. Bad input is rejected before it reaches the service layer. |
| Immutable request and response objects | Java `record` DTOs separate the API shape from the database entities. |
| Retry-safe payment | A declined payment is not saved, so the user can call the same endpoint again. |
| Documented contract | OpenAPI 3.0 spec, Swagger UI and a Postman/Insomnia collection in [`docs/`](docs/). |

### Security and data protection

| Practice | How it was applied |
|----------|--------------------|
| Passwords hashed | `BCryptPasswordEncoder` in [`SecurityConfig.java`](backend/src/main/java/com/ebookstore/config/SecurityConfig.java). |
| Stateless authentication | JWT with HMAC-SHA256 and a 24-hour expiry. Sessions are set to `STATELESS`. |
| Card data never stored | The mock gateway reads card fields to decide the result. Only method, amount, status and transaction ID are saved. |
| Secrets kept out of Git | `.gitignore` excludes `.bob/`, IDE files and build output. The repository was scanned for secrets before the push. |
| Credentials entered by the developer | The developer signed in to GitHub personally, so Bob never saw the credentials. |

### Code quality and reliability

| Practice | How it was applied |
|----------|--------------------|
| Transactions | Service methods that change data use `@Transactional`. Read-only methods use `@Transactional(readOnly = true)`. |
| Constructor injection | Dependencies are passed in through constructors, which makes them easy to replace in tests. |
| Business rules checked more than once | Stock is checked when a book is added, at checkout and at payment, and reduced only after payment succeeds. |
| Mock external service | In the simplified design ([`SampleCode.md`](SampleCode.md)), payment goes through a separate `PaymentService`. A card number ending in `0000` is declined, which makes failures easy to test. In `backend/`, checkout records the payment as `COMPLETED` and never declines. |
| Tests | 7 unit and MockMvc tests plus 40 end-to-end API tests, all passing. See [`docs/API_TEST_REPORT.md`](docs/API_TEST_REPORT.md). |
| Test against the running system | Bob started the server and called the API. This found two bugs the unit tests missed. |
| Fix, retest, commit | Each bug was fixed, tested again and committed with a message that says what changed. See the Development Log below. |

### Coding standards and design principles

| Standard or principle | How it was applied |
|-----------------------|--------------------|
| Single responsibility | Controllers handle HTTP, services hold business rules, repositories handle data access, and one exception handler formats errors. |
| Separation of API and data model | Request and response DTOs are separate from JPA entities, so the API can change without changing the tables. |
| Consistent naming | Packages `controller`, `service`, `repository`, `entity`, `dto`, `config` and `exception`. Classes end in their role, such as `OrderService` and `OrderController`. JSON fields are camelCase. |
| Fail early with clear messages | Input is validated at the edge (`@Valid`). Business errors use specific exceptions such as `ResourceNotFoundException` and `BadRequestException`, each with a readable message. |
| Don't repeat yourself | One `GlobalExceptionHandler` and shared DTO classes. The points rate is a named constant (`GiftPointsService.POINTS_RATE`). The 8% tax rate is still written inline in `OrderService` and `CartService`, and should become a constant. |
| Dependency injection | Spring injects dependencies. Services never create their own collaborators. |
| Self-documenting API | `@Tag` and `@Operation` annotations feed Swagger UI, and the OpenAPI spec is in [`docs/OPENAPI_SPEC.yaml`](docs/OPENAPI_SPEC.yaml). |
| Test the rules, not only the happy path | The API tests include 13 failure and boundary cases, and check stock, discount and total arithmetic. |
| Configuration outside code | Port, database and logging are in `application.properties`, with a separate `application-postgres.properties` profile. The JWT secret is the exception (see Known gaps). |

### Process and documentation

| Practice | How it was applied |
|----------|--------------------|
| Small, descriptive commits | Three commits with clear messages. See the Development Log below. |
| Documentation kept with the code | Every stage has its own file, and each file links to the ones it depends on. |
| Difference stated openly | [`ApiDesign.md`](ApiDesign.md) says that `backend/` is the larger version and does not match the 11-endpoint design. |
| Human in control | The developer chose what to install, which scope to keep, and when to push. |

### Known gaps

These are not done yet. A production release would need them.

| Gap | Where | What to do |
|-----|-------|-----------|
| Login is not enforced on cart, address, order and gift-point endpoints (found by the API tests) | [`SecurityConfig.java`](backend/src/main/java/com/ebookstore/config/SecurityConfig.java) ends with `.anyRequest().permitAll()`. Each controller falls back to user 1. | Require a valid token and remove the fallback to user 1. |
| `X-User-Id` header lets a caller act as any user (found by the API tests) | `resolveUserId()` in the controllers | Remove the header and take the user ID only from the token. |
| JWT secret is written in the code | [`JwtUtils.java`](backend/src/main/java/com/ebookstore/config/JwtUtils.java) | Read it from an environment variable or a secret store. |
| CSRF protection is disabled | [`SecurityConfig.java`](backend/src/main/java/com/ebookstore/config/SecurityConfig.java) | This is acceptable for stateless JWT APIs. Re-check it if cookies are ever used. |
| H2 console and Swagger UI are on | `application.properties` | Turn both off in production. |
| Database password is empty and the settings are fixed | `application.properties` | Use environment variables or a profile for production. |
| No authentication in the simplified design | [`ApiDesign.md`](ApiDesign.md) section 10 | Anyone with a `cartId` or `orderId` can read it. Add login before public use. |
| Few unit tests | `backend/src/test` | There are 7 unit tests. The 40 API tests cover the journey, but cart, gift-point and recommendation services need their own unit tests. |
| No rate limiting on login or payment | `backend/` | Add limits to slow down guessing and abuse. |
| Mock payment gateway | `PaymentService` | Replace it with a real provider and keep card data out of the system. |

---

## 8. Development Log

### Git commit history

| Commit | Date | Message | What changed |
|--------|------|---------|--------------|
| `9ef8389` | 2026-12-17 13:14 | Initial commit: E-Bookstore full-stack capstone | Full Spring Boot backend, front end, database scripts, docs and first README |
| `627d4df` | 2026-12-17 13:38 | Fix seed password hash and reset identity counters so register/login work | Changed [`data.sql`](backend/src/main/resources/data.sql) and `database/postgresql-seed.sql` |
| `e7e6274` | 2026-12-17 15:54 | Add design docs, sample code and new README | Added [`Architecture.md`](Architecture.md), [`DatabaseDesign.md`](DatabaseDesign.md), [`ApiDesign.md`](ApiDesign.md) and [`SampleCode.md`](SampleCode.md), and rewrote this README |

### Sequence of work

| Date | Step | What Bob did | Result |
|------|------|--------------|--------|
| 2026-12-16 | Full implementation | Wrote the first README, [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) and [`docs/STEP_BY_STEP_GUIDE.md`](docs/STEP_BY_STEP_GUIDE.md), and built the backend, front end and database scripts | Committed as `9ef8389` |
| 2026-12-17 | Live testing | Ran the server and found two bugs the unit tests missed: a wrong password hash for seeded users, and new IDs clashing with seeded IDs | Fixed in `627d4df` |
| 2026-12-17 | Simplified design | Wrote the architecture, database design, API design and sample code, then compiled the code and ran the full purchase journey | Committed as `e7e6274` |

The dates of the 2026-12-16 files come from their creation times. The commit hashes, dates and messages come from `git log`.
