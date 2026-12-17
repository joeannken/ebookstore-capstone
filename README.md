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

The two are separate. The code in `backend/` is the larger version and does not implement `ApiDesign.md`. `SampleCode.md` is the code for `ApiDesign.md`.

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

To run the simplified version, copy the code from [`SampleCode.md`](SampleCode.md) into a new Maven project and use the steps in section 10 of that file.

To preview the front end alone, open [`frontend/index.html`](frontend/index.html) in a browser.

---

## 6. Objective

The capstone shows that an agentic AI tool can carry a backend project from wireframes to tested code. The goals were to:

1. Turn wireframes into clear, numbered requirements.
2. Design a simple, layered backend and a small relational model.
3. Define a consistent REST API from that model.
4. Generate Spring Boot code that compiles and works.
5. Show Bob's agent behaviour in practice: reading, running, testing, finding bugs and fixing them.
6. Keep every stage documented so a reviewer can follow the path from wireframe to running code.
