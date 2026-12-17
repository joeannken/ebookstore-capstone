# Best Practices and Known Gaps

This repository holds two Spring Boot applications, so each practice below says which one it applies to. Each claim was checked against the code.

| Label | Application | Folder |
|-------|-------------|--------|
| **Full app** | The larger version: JWT login, gift points, 22 endpoints, 10 tables, port 8080 | [`backend/`](../backend/) |
| **Simple app** | The version built from the design documents: 11 endpoints, 5 tables, no login, port 8081 | [`simple-bookstore/`](../simple-bookstore/) |
| **Both** | Applies to the two applications | |
| **Docs** | Applies to the documents or the process | |

The last section lists what is not done yet.

## Design and architecture

| Practice | Applies to | How it was applied |
|----------|-----------|--------------------|
| Layered architecture | Both | Controller, service and repository layers. Controllers handle HTTP only, services hold business rules, repositories handle data access. See [`Architecture.md`](../Architecture.md). |
| Design before code | Docs | Each stage used the previous stage's output: wireframes, requirements, architecture, database, API, then code. |
| Smallest scope that fits | Simple app | Only the 11 endpoints the journey needs. [`ApiDesign.md`](../ApiDesign.md) section 10 explains what was left out and why. |
| Traceability | Docs | [`ApiDesign.md`](../ApiDesign.md) section 9 maps every endpoint to a wireframe step. |

## Database

| Practice | Applies to | How it was applied |
|----------|-----------|--------------------|
| Exact money values | Both | Amounts are `DECIMAL(10,2)` in SQL and `BigDecimal` in Java, never `double`. |
| Foreign keys | Both | Every relationship has a foreign key. |
| `UNIQUE` rules | Simple app | ISBN, order number, one order per cart and one payment per order. See [`DatabaseDesign.md`](../DatabaseDesign.md). |
| `CHECK` rules | Simple app | `price >= 0`, `stock_quantity >= 0` and `quantity >= 1`, declared with `@Check`. The full app's `schema.sql` has no `CHECK` rules. |
| Price snapshot | Both | The simple app copies the price into `CartItem.unit_price`. The full app copies it into `order_items.unit_price` when an order is placed. Later price changes do not alter these records. |
| Calculated values not stored | Simple app | `lineTotal` and the cart total are calculated, so they cannot go out of step with the lines. |
| Lazy loading | Full app | Entity relationships use `FetchType.LAZY` (7 places). |
| Schema in version control | Full app | Tables and seed data are in SQL scripts (`schema.sql`, `data.sql`, [`database/`](../database/)). Hibernate does not change the schema (`ddl-auto=none`). |
| Schema generated from entities | Simple app | Hibernate creates the tables on start (`ddl-auto=create-drop`). Suitable for a demo, not for production. |
| Same SQL on two databases | Full app | H2 runs in `MODE=PostgreSQL`, so development and deployment use similar SQL. |

## API design

| Practice | Applies to | How it was applied |
|----------|-----------|--------------------|
| REST conventions | Both | Nouns in the paths, HTTP verbs for actions, and `201` for created resources. |
| Meaningful status codes | Both | `400` bad input, `404` not found. The simple app also uses `402` payment declined and `409` conflict. See [`ApiDesign.md`](../ApiDesign.md) section 8. |
| One error format | Both | Every failure goes through a single `GlobalExceptionHandler` class. The simple app returns `{ "status": ..., "message": ... }`, as documented. |
| Input validation | Both | Request objects use annotations such as `@NotBlank`, and controllers use `@Valid`, so bad input is rejected before it reaches the service layer. |
| Immutable request and response objects | Simple app | Java `record` DTOs (11) keep the API shape apart from the database entities. The full app uses Lombok DTO classes. |
| Retry-safe payment | Simple app | A declined payment is not saved, so the user can call the same endpoint again. |
| Documented contract | Full app | OpenAPI 3.0 spec, Swagger UI (`@Tag` and `@Operation` annotations) and a Postman/Insomnia collection in [`docs/`](.). |

## Security and data protection

| Practice | Applies to | How it was applied |
|----------|-----------|--------------------|
| Passwords hashed | Full app | `BCryptPasswordEncoder` in [`SecurityConfig.java`](../backend/src/main/java/com/ebookstore/config/SecurityConfig.java). |
| Stateless authentication | Full app | JWT with HMAC-SHA256 and a 24-hour expiry. Sessions are set to `STATELESS`. |
| Card data never stored | Both | Only the method, amount, status and transaction ID are saved. The full app ignores card fields and records the payment as `COMPLETED`. The simple app reads the card number only to decide approval. |
| Secrets kept out of Git | Docs | `.gitignore` excludes `.bob/`, IDE files, build output, logs and `.env` files. The repository was scanned for secrets before the first push. |
| Credentials entered by the developer | Docs | The developer signed in to GitHub personally, so Bob never saw the credentials. |

## Code quality and reliability

| Practice | Applies to | How it was applied |
|----------|-----------|--------------------|
| Transactions | Both | Service methods that change data use `@Transactional` (11 in the full app). The simple app also marks read-only methods with `@Transactional(readOnly = true)`. |
| Constructor injection | Both | Dependencies are passed in through constructors (`@RequiredArgsConstructor` in the full app, explicit constructors in the simple app). |
| Business rules checked more than once | Both | Stock is checked when a book is added to the cart and again at checkout. The simple app also checks it at payment and reduces stock only after payment succeeds. |
| Mock external service | Simple app | Payment goes through a separate `PaymentService`. A card number ending in `0000` is declined, which makes failures easy to test. |
| Tests | Both | Full app: 7 unit and MockMvc tests and 40 end-to-end API tests. Simple app: 81 design-traceability checks. See [`API_TEST_REPORT.md`](API_TEST_REPORT.md) and [`DESIGN_TRACEABILITY.md`](DESIGN_TRACEABILITY.md). |
| Test against the running system | Both | Bob started each server and called the API. On the full app this found two bugs the unit tests missed. |
| Fix, retest, commit | Docs | Each bug was fixed, tested again and committed with a message that says what changed. See [`DEVELOPMENT_LOG.md`](DEVELOPMENT_LOG.md). |

## Coding standards and design principles

| Standard or principle | Applies to | How it was applied |
|-----------------------|-----------|--------------------|
| Single responsibility | Both | Controllers handle HTTP, services hold business rules, repositories handle data access, and one exception handler formats errors. |
| Separation of API and data model | Both | Request and response DTOs are separate from JPA entities, so the API can change without changing the tables. |
| Consistent naming | Both | Packages `controller`, `service`, `repository`, `entity`, `dto` and `exception`, plus `config` in the full app. Classes end in their role, such as `OrderService` and `OrderController`. JSON fields are camelCase. |
| Fail early with clear messages | Both | Input is validated at the edge (`@Valid`). Business errors use specific exceptions with readable messages. |
| Don't repeat yourself | Full app | One `GlobalExceptionHandler`, shared DTO classes and a named constant for the points rate (`GiftPointsService.POINTS_RATE`). The 8% tax rate is still written inline in `CartService` and `OrderService`, and should become a constant. |
| Test the rules, not only the happy path | Full app | The API tests include failure and boundary cases (404, 400, 401, too much stock, cancelling twice) and check the stock, discount and total arithmetic. |
| Configuration outside code | Full app | Port, database and logging are in `application.properties`, with a separate `application-postgres.properties` profile. The JWT secret is the exception (see the gaps below). |

## Process and documentation

| Practice | Applies to | How it was applied |
|----------|-----------|--------------------|
| Small, descriptive commits | Docs | Commit messages say what changed. See [`DEVELOPMENT_LOG.md`](DEVELOPMENT_LOG.md). |
| Documentation kept with the code | Docs | Every stage has its own file, and each file links to the ones it depends on. |
| Difference stated openly | Docs | [`ApiDesign.md`](../ApiDesign.md) says that `backend/` is the larger version and does not match the 11-endpoint design. |
| Generated code is reproducible | Simple app | [`extract-from-samplecode.ps1`](../simple-bookstore/extract-from-samplecode.ps1) rebuilds the project from [`SampleCode.md`](../SampleCode.md). No code is typed by hand. |
| Prompts recorded | Docs | [`PROMPTS.md`](PROMPTS.md) lists the prompts used. |
| Human in control | Docs | The developer chose what to install, which scope to keep, and when to push. |

## Known gaps

These are not done yet. A production release would need them.

| Gap | Applies to | Where | What to do |
|-----|-----------|-------|-----------|
| Login is not enforced on cart, address, order and gift-point endpoints (found by the API tests) | Full app | [`SecurityConfig.java`](../backend/src/main/java/com/ebookstore/config/SecurityConfig.java) ends with `.anyRequest().permitAll()`. Each controller falls back to user 1. | Require a valid token and remove the fallback to user 1. |
| `X-User-Id` header lets a caller act as any user (found by the API tests) | Full app | `resolveUserId()` in the controllers | Remove the header and take the user ID only from the token. |
| JWT secret is written in the code | Full app | [`JwtUtils.java`](../backend/src/main/java/com/ebookstore/config/JwtUtils.java) | Read it from an environment variable or a secret store. |
| CSRF protection is disabled | Full app | [`SecurityConfig.java`](../backend/src/main/java/com/ebookstore/config/SecurityConfig.java) | Acceptable for stateless JWT APIs. Re-check it if cookies are ever used. |
| CORS allows any origin | Full app | [`SecurityConfig.java`](../backend/src/main/java/com/ebookstore/config/SecurityConfig.java) | List the allowed origins. |
| H2 console and Swagger UI are on | Full app | `application.properties` | Turn both off in production. |
| Database password is empty and the settings are fixed | Full app | `application.properties` | Use environment variables or a profile for production. |
| The PostgreSQL profile has a default password | Full app | `application-postgres.properties` | Replace it and read it from the environment. |
| No authentication | Simple app | [`ApiDesign.md`](../ApiDesign.md) section 10 | Anyone with a `cartId` or `orderId` can read it. Add login before public use. |
| Few unit tests | Full app | `backend/src/test` | There are 7 unit tests. The 40 API tests cover the journey, but cart, gift-point and recommendation services need their own unit tests. |
| No rate limiting on login or payment | Full app | `backend/` | Add limits to slow down guessing and abuse. |
| Mock payment gateway | Both | `PaymentService` in the simple app, `OrderService` in the full app | Replace it with a real provider and keep card data out of the system. |
| Status badge text is wrong | Full app | Front end | It says "Connected (Spring Boot & PostgreSQL)" while the app runs H2 by default. |
