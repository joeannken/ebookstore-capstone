# E-Bookstore: Built with IBM Bob

An online bookstore backend designed and built with **IBM Bob**, an agentic AI development tool. Bob read the wireframes, then produced the requirements, architecture, database design, REST API and working Spring Boot code, and tested it against a running server.

| | |
|---|---|
| **Language and framework** | Java 17, Spring Boot 3.2 |
| **Database** | H2 in memory (default), PostgreSQL (optional) |
| **Build** | Maven |
| **Tests** | 7 unit tests, 40 end-to-end API tests, 81 design-traceability checks. All pass. |

## Contents

1. [What is in this repository](#what-is-in-this-repository)
2. [Quick start](#quick-start)
3. [Business flow](#business-flow)
4. [How Bob built it](#how-bob-built-it)
5. [Test evidence](#test-evidence)
6. [Design traceability](#design-traceability)
7. [Repository layout](#repository-layout)
8. [Documentation index](#documentation-index)
9. [Known gaps](#known-gaps)

## What is in this repository

There are two applications. They are separate and run side by side.

| | **Full app** | **Simple app** |
|---|---|---|
| Folder | [`backend/`](backend/) | [`simple-bookstore/`](simple-bookstore/) |
| Purpose | A larger implementation: JWT login, gift points, recommendations, 48-hour order cancellation, web front end | The smallest app that follows the design documents exactly |
| Design | [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) and [`docs/OPENAPI_SPEC.yaml`](docs/OPENAPI_SPEC.yaml) | [`Architecture.md`](Architecture.md), [`DatabaseDesign.md`](DatabaseDesign.md), [`ApiDesign.md`](ApiDesign.md) |
| API | 22 endpoints | 11 endpoints, no login |
| Tables | 10 | 5 |
| Port | 8080 | 8081 |
| Tests | 7 unit tests, 40 API tests | 81 traceability checks |
| Source | Written code | Generated from [`SampleCode.md`](SampleCode.md) by a script |

The full app does **not** implement `ApiDesign.md`. The simple app does, and the traceability tests prove it.

## Quick start

**Prerequisites:** Java 17 or later and Maven 3.8 or later.

### Full app (port 8080)

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

| URL | What it is |
|-----|-----------|
| http://localhost:8080 | The web application |
| http://localhost:8080/swagger-ui.html | Interactive API documentation |
| http://localhost:8080/h2-console | Database console (see the note below) |

Seeded login: `john.doe@example.com` / `Password123!`

**H2 console:** the login page pre-fills a different URL that fails with "Connection refused". Change **JDBC URL** to `jdbc:h2:mem:ebookstoredb`. User `sa`, empty password. Open the clean address above, not an old `login.do?jsessionid=...` link. For the simple app use `jdbc:h2:mem:bookstoredb`.

### Simple app (port 8081)

```powershell
cd simple-bookstore
mvn -DskipTests package
java -jar target/bookstore-1.0.0.jar --server.port=8081
```

### Stand-alone front end

[`frontend/`](frontend/) is a copy of the web page that `backend/` serves from `backend/src/main/resources/static/`. It is the same code, with one difference: `js/api.js` calls `http://localhost:8080/api` instead of the relative path `/api`. You can open [`frontend/index.html`](frontend/index.html) straight from disk. It shows built-in sample books, and it uses the live API when the full app is running on port 8080. It loads fonts and icons from the internet. Keep the two copies in step if you change the page.

## Business flow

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
| Checkout | Enter a delivery address. The system checks the cart and stock, then creates an order. |
| Payment | Pay by credit or debit card. In the simple app a decline keeps the order `PENDING` so the user can retry. |
| Confirmation | A successful payment confirms the order, reduces stock and closes the cart. |

## How Bob built it

Each stage used the previous stage's output as input.

```mermaid
flowchart LR
    W[Wireframes] --> R[Requirements] --> A[Architecture] --> D[Database design] --> P[REST API] --> S[Spring Boot code] --> T[Run and test]
```

| Stage | What Bob did | Result |
|-------|--------------|--------|
| Analyze wireframes | Read the six wireframe images | Journey and screens identified |
| Requirements and architecture | Wrote numbered requirements and chose a layered Spring Boot design | [`Architecture.md`](Architecture.md) |
| Database design | Designed five entities with keys, constraints and relationships, and checked the SQL on H2 | [`DatabaseDesign.md`](DatabaseDesign.md) |
| REST API | Defined 11 endpoints with request bodies, response bodies and status codes | [`ApiDesign.md`](ApiDesign.md) |
| Code | Generated entities, repositories, services and controllers, compiled them and ran the full journey | [`SampleCode.md`](SampleCode.md) |
| Test and fix | Started the servers, called the API, found bugs, fixed them and tested again | [`docs/API_TEST_REPORT.md`](docs/API_TEST_REPORT.md) |

Bob worked as an agent, not only a code suggester. It read project files, ran commands, edited files, called the live API and checked the results. It installed missing tools, found two bugs the unit tests missed (a wrong seed password hash and clashing IDs on registration), fixed both, and pushed the fix. The developer made the decisions: what to install, which scope to keep, and signing in to GitHub personally, so no credentials were shared.

See [`docs/DEVELOPMENT_LOG.md`](docs/DEVELOPMENT_LOG.md) for the commit history and [`docs/PROMPTS.md`](docs/PROMPTS.md) for the prompts used.

## Test evidence

Run on 2026-12-17 with Java 17.0.21 and Maven 3.9.9. Full report: [`docs/API_TEST_REPORT.md`](docs/API_TEST_REPORT.md). Raw output: [`docs/API_TEST_RESULTS.txt`](docs/API_TEST_RESULTS.txt).

| Check | Application | Result |
|-------|-------------|--------|
| `mvn test` (unit and MockMvc) | Full app | 7 run, 0 failures. `BUILD SUCCESS` |
| End-to-end API tests, [`docs/api-tests.ps1`](docs/api-tests.ps1) | Full app | **40 of 40 passed** against the running server |
| Design traceability, [`simple-bookstore/traceability-tests.ps1`](simple-bookstore/traceability-tests.ps1) | Simple app | **81 of 81 passed** |

The API tests cover browse, filter, search, details, register, login, cart, address, checkout with gift points, order history, 48-hour cancellation with refund and Buy It Again. They include failure cases (404, 400, 401, too much stock, cancelling twice) and check the arithmetic: a 50-point redemption gives a 5.00 discount, and the order total is (subtotal − discount) + 8% tax. The tests also found 2 security issues, listed under [Known gaps](#known-gaps).

To repeat the demo:

```powershell
cd backend
mvn spring-boot:run                                          # terminal 1
powershell -ExecutionPolicy Bypass -File docs/api-tests.ps1  # terminal 2, from the repository root
```

## Design traceability

The documents and the running app must match. For the simple design this is checked by running the app and comparing it with the documents. Report: [`docs/DESIGN_TRACEABILITY.md`](docs/DESIGN_TRACEABILITY.md). Raw output: [`simple-bookstore/TRACEABILITY_RESULTS.txt`](simple-bookstore/TRACEABILITY_RESULTS.txt).

```mermaid
flowchart LR
    DOC["DatabaseDesign.md + ApiDesign.md"] --> SC[SampleCode.md]
    SC -->|extract-from-samplecode.ps1| SB[simple-bookstore/]
    SB -->|mvn package, run on port 8081| APP[Running app]
    APP -->|81 checks| DOC
```

| What was compared | Result |
|-------------------|--------|
| Database: 5 tables, every column and type, 5 primary keys, 4 foreign keys, 5 unique rules, 3 CHECK rules | Match |
| Database behaviour: defaults, refused bad data, cascade and restrict | Match |
| API: all 11 endpoints called, no other endpoint used | Match |
| API: the 7 JSON objects have exactly the documented fields | Match |
| API: status codes 400, 402, 404 and 409 in the documented format, and the full purchase journey including a declined payment and a retry | Match |

The first run scored 59 of 71. It found 5 real defects in the sample code, which were fixed in `SampleCode.md`. Details are in the report.

## Repository layout

```text
.
├── README.md                    This file
├── Architecture.md              Simple design: requirements and architecture
├── DatabaseDesign.md            Simple design: 5 tables
├── ApiDesign.md                 Simple design: 11 endpoints
├── SampleCode.md                Code for the simple design
├── backend/                     Full app (Spring Boot, port 8080)
├── simple-bookstore/            Simple app, generated from SampleCode.md (port 8081)
├── frontend/                    Stand-alone copy of the full app's web page
├── database/                    PostgreSQL schema and seed scripts
└── docs/                        Reports, specifications, guides and logs
```

## Documentation index

| Document | Contents |
|----------|----------|
| [`docs/API_TEST_REPORT.md`](docs/API_TEST_REPORT.md) | Test report and working demo for the full app |
| [`docs/DESIGN_TRACEABILITY.md`](docs/DESIGN_TRACEABILITY.md) | Proof that the simple design matches the running app |
| [`docs/BEST_PRACTICES.md`](docs/BEST_PRACTICES.md) | Best practices followed, by application, and the known gaps |
| [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) | Architecture of the full app, with diagrams |
| [`docs/OPENAPI_SPEC.yaml`](docs/OPENAPI_SPEC.yaml) | OpenAPI 3.0 specification of the full app |
| [`docs/API_TESTING_COLLECTION.json`](docs/API_TESTING_COLLECTION.json) | Postman / Insomnia collection |
| [`docs/STEP_BY_STEP_GUIDE.md`](docs/STEP_BY_STEP_GUIDE.md) | Step-by-step guide, including PostgreSQL setup with [`database/`](database/) |
| [`docs/DEVELOPMENT_LOG.md`](docs/DEVELOPMENT_LOG.md) | Commit history and sequence of work |
| [`docs/PROMPTS.md`](docs/PROMPTS.md) | The prompts used to build the project |

## Known gaps

The full list is in [`docs/BEST_PRACTICES.md`](docs/BEST_PRACTICES.md#known-gaps). The most important ones for the full app:

- Login is not enforced on cart, address, order and gift-point endpoints (`.anyRequest().permitAll()`, with a fallback to user 1).
- The `X-User-Id` header lets a caller act as any user.
- The JWT secret is written in the code.
- The H2 console and Swagger UI are on.

These need fixing before any public use. The simple app has no login at all by design.
