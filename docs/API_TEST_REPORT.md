# E-Bookstore: Test Report and Working Demo

This report shows that the application in [`backend/`](../backend/) builds, starts and works. Every result below comes from a run on 2026-12-17 on Windows with Java 17.0.21 and Maven 3.9.9. The raw output is in [`API_TEST_RESULTS.txt`](API_TEST_RESULTS.txt).

| Check | Result |
|-------|--------|
| Unit and MockMvc tests (`mvn test`) | 7 run, 0 failures, 0 errors. `BUILD SUCCESS` |
| End-to-end API tests ([`api-tests.ps1`](api-tests.ps1)) | 40 of 40 passed |
| Server start (`mvn spring-boot:run`) | Starts on port 8080 with the H2 in-memory database |
| Known issues found | 2 (see section 5). They are reported, not hidden. |

The tests cover the full customer journey: browse, details, register, cart, address, checkout with gift points, order history, 48-hour cancellation and Buy It Again.

---

## 1. How to reproduce

```powershell
# Terminal 1: start the application
cd backend
mvn spring-boot:run

# Terminal 2: run the 40 API tests (about 10 seconds)
powershell -ExecutionPolicy Bypass -File docs/api-tests.ps1

# Unit and MockMvc tests (no server needed)
cd backend
mvn test
```

The API script registers new users each time, so it can be run more than once against the same server. It exits with code 0 when every test passes and 1 otherwise.

Interactive alternatives: Swagger UI at http://localhost:8080/swagger-ui.html, or import [`API_TESTING_COLLECTION.json`](API_TESTING_COLLECTION.json) into Postman or Insomnia.

---

## 2. Unit and integration tests (`mvn test`)

| Test class | Tests | What it checks |
|------------|-------|----------------|
| `BookControllerTest` | 2 | Catalogue and filter responses through MockMvc |
| `OrderControllerTest` | 2 | Checkout and order history endpoints through MockMvc |
| `OrderServiceTest` | 2 | Business rules in the service layer |
| `EBookstoreApplicationTests` | 1 | The application context loads |
| **Total** | **7** | 0 failures, 0 errors, 0 skipped |

---

## 3. End-to-end API test cases

Each case sends a real HTTP request to the running server and checks the status code and the response content. "Expected" is what the test asserts.

### Catalogue

| ID | Request | Expected | Result |
|----|---------|----------|--------|
| C01 | `GET /api/books` | 200, at least 10 books | Pass (10) |
| C02 | `GET /api/books?categoryId=1` | 200, every book in category 1 | Pass (3) |
| C03 | `GET /api/books?query=machine` | 200, at least 1 match | Pass (1) |
| C04 | `GET /api/books/1` | 200, title and tentative delivery date present | Pass |
| C05 | `GET /api/books/9999` | 404 | Pass |
| C06 | `GET /api/books/1/related` | 200 | Pass |
| C07 | `GET /api/categories` | 200, non-empty list | Pass (5) |
| C08 | `GET /api/brands` | 200, non-empty list | Pass (6) |

### Authentication

| ID | Request | Expected | Result |
|----|---------|----------|--------|
| A01 | `POST /api/auth/register` with new email | 201 and a JWT token | Pass |
| A02 | Register the same email again | 400 | Pass |
| A03 | Register with a 3-character password | 400 | Pass |
| A04 | Login as the seeded user | 200 and a token | Pass |
| A05 | Login with a wrong password | 401 | Pass |
| A06 | Login with an invalid email and empty password | 400 | Pass |

### Cart

| ID | Request | Expected | Result |
|----|---------|----------|--------|
| K01 | `GET /api/cart` for a new customer | Empty cart | Pass |
| K02 | `POST /api/cart/items` book 1, quantity 2 | Item count 2, subtotal = 2 x price (89.98) | Pass |
| K03 | Add with quantity 0 | 400 | Pass |
| K04 | Add book 9999 | 404 | Pass |
| K05 | Add quantity 99999 | 400 (exceeds stock) | Pass |
| K06 | `PUT /api/cart/items/{id}` quantity 3 | Item count 3 | Pass |
| K07 | `DELETE /api/cart/items/{id}` | Cart is empty | Pass |

### Address and checkout

| ID | Request | Expected | Result |
|----|---------|----------|--------|
| D01 | `POST /api/addresses` | 201 with an ID | Pass |
| D02 | Address with no city | 400 | Pass |
| D03 | `GET /api/addresses` | Contains the new address | Pass |
| D04 | Checkout with an empty cart | 400 | Pass |
| D05 | `POST /api/orders/checkout` with 2 books | 201, status `CONFIRMED`, transaction ID present | Pass |
| D06 | Redeem 50 points | Discount of 5.00 | Pass |
| D07 | Check the total | (89.98 - 5.00) + 8% tax = 91.78 | Pass |
| D08 | `GET /api/cart` after checkout | Cart is empty | Pass |
| D09 | Check book stock | Reduced by 2 (35 to 33) | Pass |

### Orders

| ID | Request | Expected | Result |
|----|---------|----------|--------|
| O01 | `GET /api/orders` | Lists the order, `canCancel` is true | Pass |
| O02 | `GET /api/orders/{id}` | Returns the same order number | Pass |
| O03 | `GET /api/orders/999999` | 404 | Pass |
| O04 | A different customer reads this order | Rejected (400 returned) | Pass |
| O05 | `POST /api/orders/{id}/cancel` | Status `CANCELED`, refund 91.78, 50 points restored | Pass |
| O06 | Check book stock after cancel | Back to 35 | Pass |
| O07 | Cancel the same order again | 400 | Pass |
| O08 | `POST /api/orders/{id}/buy-again` | Cart refilled with 2 items | Pass |
| O09 | `GET /api/gift-points` | Returns a balance | Pass |
| O10 | `GET /api/recommendations/user/{id}` | 200 | Pass |

**Total: 40 of 40 passed.**

---

## 4. Sample of the live demo

These are the real responses from the run.

**Add to cart:** `POST /api/cart/items` with `{"bookId":1,"quantity":2}`
```json
{ "items": [ { "id": 1, "bookId": 1, "title": "Designing Machine Learning Systems",
               "unitPrice": 44.99, "quantity": 2, "totalPrice": 89.98 } ],
  "itemCount": 2, "subtotal": 89.98, "estimatedTax": 7.20, "shippingFee": 0, "estimatedTotal": 97.18 }
```

**Checkout:** `POST /api/orders/checkout` with `{"shippingAddressId":3,"paymentMethod":"CREDIT_CARD","redeemPoints":50}`
```json
{ "orderId": 3, "orderNumber": "ORD-562699-864", "status": "CONFIRMED",
  "subtotal": 89.98, "discountFromPoints": 5.00, "pointsRedeemed": 50,
  "taxAmount": 6.80, "shippingFee": 0, "totalAmountPaid": 91.78,
  "transactionId": "TXN-8CF7F191-9F6", "canCancel": true, "hoursRemainingToCancel": 48.0 }
```

**Cancel:** `POST /api/orders/3/cancel`
```json
{ "orderId": 3, "status": "CANCELED", "refundAmount": 91.78, "pointsRestored": 50,
  "message": "Order canceled successfully within 48 hours. Full refund of $91.78 initiated to original payment method." }
```

**Error responses** use one format with the status, a message and the path:
```json
{ "status": 404, "message": "Book not found with ID: 9999", "error": "Not Found", "path": "/api/books/9999" }
```

---

## 5. Known issues found while testing

The tests found these. They are not fixed yet and are not counted in the 40.

| ID | Issue | Evidence | Impact |
|----|-------|----------|--------|
| X01 | `GET /api/orders`, `/api/cart`, `/api/addresses` and `/api/gift-points` work with no login token. They fall back to user 1. | `resolveUserId()` in [`OrderController.java`](../backend/src/main/java/com/ebookstore/controller/OrderController.java) returns `1L`. [`SecurityConfig.java`](../backend/src/main/java/com/ebookstore/config/SecurityConfig.java) ends with `.anyRequest().permitAll()`. | Anyone can read and change user 1's data. |
| X02 | A caller can send an `X-User-Id` header to act as any user. | `GET /api/orders` with `X-User-Id: 1` and no token returned user 1's orders. | Any user's data can be read by changing a number. |

These were left in on purpose for easy evaluation (the code comment says "Default user for seamless evaluation"). They must be removed before real use. The fix is to require a valid token on cart, address, order and gift-point endpoints, remove the `1L` fallback and the `X-User-Id` header, and add tests that expect 401 without a token. [`api-tests.ps1`](api-tests.ps1) will then print `FIXED` for X01 and X02.

Other observations:
- The simplified design in [`ApiDesign.md`](../ApiDesign.md) is a separate, smaller design with its own app in [`simple-bookstore/`](../simple-bookstore/). The 40 tests here cover the larger application in `backend/`, not that app. The simplified app is checked against its documents by the 81 checks in [`DESIGN_TRACEABILITY.md`](DESIGN_TRACEABILITY.md).
- O04 returns 400 when one customer reads another's order. A 403 or 404 would be more precise.
- Payment is simulated. The checkout does not decline any card, so a declined-payment test is not possible in this application.
