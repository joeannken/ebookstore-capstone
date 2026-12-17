# Design Traceability: Do the Documents Match the Running App?

This report answers one question: **does the application use the tables and endpoints that the design documents describe?**

The answer is yes. The proof is a script that reads the documents, runs the app, and compares them. It passed **81 of 81 checks** on 2026-12-17. The raw output is in [`simple-bookstore/TRACEABILITY_RESULTS.txt`](../simple-bookstore/TRACEABILITY_RESULTS.txt).

---

## 1. The chain: document, code, running app

```
DatabaseDesign.md ─┐                                    ┌─> live database tables, keys, constraints
ApiDesign.md      ─┼─> SampleCode.md ─> simple-bookstore/ ─┤
Architecture.md   ─┘   (code in the    (built from that   └─> live HTTP endpoints, JSON, status codes
                        document)       code, unchanged)
```

| Link | How it is made | Evidence |
|------|----------------|----------|
| Documents to code | [`SampleCode.md`](../SampleCode.md) implements them | Package, class and endpoint names follow the documents |
| Code to project | [`extract-from-samplecode.ps1`](../simple-bookstore/extract-from-samplecode.ps1) copies each code block in `SampleCode.md` into [`simple-bookstore/`](../simple-bookstore/). No code is typed by hand. | 28 source files, `mvn package` gives `BUILD SUCCESS` |
| Project to running app | `java -jar target/bookstore-1.0.0.jar --server.port=8081` | App serves 5 sample books |
| Running app compared with documents | [`traceability-tests.ps1`](../simple-bookstore/traceability-tests.ps1) | 81 of 81 checks passed |

The simplified app runs on port **8081**, so it can run beside the larger app in `backend/` (port 8080).

---

## 2. Part 1: database tables match `DatabaseDesign.md`

The script asks the live H2 database what it contains (through the H2 console) and compares it with the document.

| Document says | Check | Result |
|---------------|-------|--------|
| 5 tables: Product, Cart, CartItem, Order, Payment | T01: the database has exactly these 5 tables (`PRODUCT`, `CART`, `CART_ITEM`, `ORDERS`, `PAYMENT`) | Pass |
| Product has 10 columns, with the listed types and lengths | T02 | Pass |
| Cart has 3 columns | T03 | Pass |
| CartItem has 5 columns | T04 | Pass |
| Order has 12 columns | T05 | Pass |
| Payment has 7 columns | T06 | Pass |
| 5 primary keys (section 3) | K01 | Pass |
| 4 foreign keys with `CASCADE` or `RESTRICT` (section 3) | K02 | Pass |
| 5 unique rules: isbn; cart+product; order cart; order number; payment order | K03 | Pass |
| `price >= 0`, `stock_quantity >= 0`, `quantity >= 1` | K04 (3 CHECK constraints found) | Pass |

The column checks also fail if the database has a column the document does not list.

### Constraint and default behaviour (D01 to D16)

A table can look right and still behave wrongly. So the script inserts temporary rows and checks that the database accepts or refuses them as the document says. It deletes the rows afterwards.

| Check | What the database must do | Result |
|-------|---------------------------|--------|
| D01 | New cart gets status `ACTIVE` and a creation time | Pass |
| D02 | New product gets stock 0 | Pass |
| D03, D04 | Refuse a negative price and a negative stock | Pass |
| D05 | Refuse a duplicate ISBN | Pass |
| D06 | Refuse a product with no title | Pass |
| D07 | Refuse a cart line with quantity 0 | Pass |
| D08 | Refuse the same book twice in one cart | Pass |
| D09 | Refuse deleting a product that is in a cart (`RESTRICT`) | Pass |
| D10 | New order gets status `PENDING` and an order date | Pass |
| D11, D12 | Refuse a second order for one cart, and a duplicate order number | Pass |
| D13 | Payment gets a payment date | Pass |
| D14 | Refuse a second payment for one order | Pass |
| D15 | Refuse deleting a cart that has an order (`RESTRICT`) | Pass |
| D16 | Deleting a cart deletes its lines (`CASCADE`) | Pass |

A refusal only counts when the error is the right kind. A "duplicate key" refusal does not pass a "not null" check.

Check `F06` confirms that no table has a card number, expiry or CVV column, which matches "Card numbers are never stored".

---

## 3. Part 2: endpoints match `ApiDesign.md`

The script reads the list of endpoints from `ApiDesign.md`, then calls each one on the live server.

| Check | What it proves | Result |
|-------|----------------|--------|
| S01 | `ApiDesign.md` lists 11 endpoints | Pass |
| E01 | **All 11 documented endpoints were called** (list below) | Pass |
| E02 | **No call used an endpoint that is not in the document** | Pass |

| # | Endpoint | Called by |
|---|----------|-----------|
| 1 | `GET /api/products` | P01 to P05 |
| 2 | `GET /api/products/filters` | P06 |
| 3 | `GET /api/products/{productId}` | P07 to P09, F03 |
| 4 | `POST /api/carts` | C01, C02 |
| 5 | `GET /api/carts/{cartId}` | C03, C04, F04 |
| 6 | `POST /api/carts/{cartId}/items` | C05 to C10, F05 |
| 7 | `PUT /api/carts/{cartId}/items/{cartItemId}` | C11 to C13 |
| 8 | `DELETE /api/carts/{cartId}/items/{cartItemId}` | C14, C15 |
| 9 | `POST /api/orders` | O01 to O08 |
| 10 | `POST /api/orders/{orderId}/payment` | Y01 to Y13 |
| 11 | `GET /api/orders/{orderId}` | F01, F02 |

### JSON shapes

`ApiDesign.md` section 1 lists the fields of 7 objects. The script reads those lists and checks that the live responses have **exactly** those fields (no missing and no extra fields).

| Object | Checked in |
|--------|-----------|
| Product | P02, P08 |
| Cart | C02 |
| CartItem | C06 |
| Order | O06 |
| Address | O07 |
| Payment | Y10 |
| Error | every error check (`IsError`) |

### Status codes and rules

| Documented behaviour | Checks | Result |
|----------------------|--------|--------|
| 404 for an unknown product, cart, item or order, in the `{status, message}` format | P09, C04, C10, C13, C15, O03, Y13, F02 | Pass |
| 400 for bad input (quantity 0, missing city, bad method, bad CVV, malformed JSON) | C09, C12, O02, Y01 to Y05 | Pass |
| 409 for too much stock, a second checkout, paying twice, and a checked-out cart | C08, O08, Y12, F05 | Pass |
| 402 for a declined card, and the order stays `PENDING` with no payment saved | Y06 to Y08 | Pass |
| A retry with a good card gives `CONFIRMED` and payment `SUCCESS`, 201 | Y09 | Pass |
| Totals: 2 x 149.00 = 298.00; a third copy gives 447.00; update to 1 gives 149.00 | C05, C07, C11 | Pass |
| Order number looks like `ORD-2026-00001` | O05 | Pass |
| After payment: stock falls by 2 and the cart becomes `CHECKED_OUT` | F03, F04 | Pass |

---

## 4. What the first run found

The first run of the script scored **59 of 71**. I did not hide this. It found **5 real defects** in `SampleCode.md`: 4 places where the code did not match the documents, and 1 place where bad input caused a server error. I fixed the code in `SampleCode.md`, rebuilt, and ran again. That first run reported 71 checks instead of 81 because some checks crashed before they could report (see the script bugs below).

| # | Finding | Document said | Code did | Fix in `SampleCode.md` |
|---|---------|---------------|----------|------------------------|
| 1 | Missing CHECK constraints | `price >= 0`, `stock_quantity >= 0`, `quantity >= 1` | The database accepted negative price, negative stock and quantity 0 | Added `@Check` on the 3 fields |
| 2 | Missing defaults | `stock_quantity` 0; status `ACTIVE` and `PENDING`; timestamps default to now | Only Java field initial values, no database default. An insert without stock failed. | Added `@ColumnDefault` on 6 fields |
| 3 | Missing `ON DELETE CASCADE` | Deleting a cart removes its lines | The cart-to-line link was `RESTRICT` | Added `@OnDelete(action = CASCADE)` |
| 4 | Description column too short | `description` is `TEXT` | `VARCHAR(1000)` | `columnDefinition = "TEXT"` |
| 5 | Server error instead of a clear message | A bad request gets 400 | A payment request with no `cardNumber` or `paymentMethod` crashed with **500** | Added `@NotNull` so it returns 400 |

Findings 1 to 4 are database mismatches. Finding 5 is a defect in the API. It was not in the documents, but the 500 broke the rule that bad input returns the documented 400.

Other first-run problems were bugs in my test script, not in the app. A function named `Diff` clashed with a PowerShell command (`Diff` is an alias of `Compare-Object`), and a parameter named `$Shape` clashed with the `$shape` table because PowerShell variable names are not case-sensitive. I fixed both. Several checks that crashed on these bugs did not report at all, which is why the first run had 71 checks and not 81.

One first-run failure, `P01` (6 books instead of 5), I did not investigate. The first run had already added and removed temporary rows in the same database, and the app had not been restarted since I probed it by hand. I restarted the app on a fresh database before the second run, and `P01` passed there. The cause of the 6 is therefore not established.

After the fixes the second run scored 80 of 81. The one failure (`T02`) was an expectation I had got wrong. H2 reports `TEXT` as `CHARACTER VARYING` with a length of 1,000,000,000, not as a large-object type. I corrected the expectation. It still fails for the old `VARCHAR(1000)`, so it can still catch finding 4. The third run scored **81 of 81**.

---

## 5. How to repeat it

```powershell
# 1. Build the app from the code in SampleCode.md
powershell -ExecutionPolicy Bypass -File simple-bookstore/extract-from-samplecode.ps1
cd simple-bookstore
mvn -DskipTests package

# 2. Start it (terminal 1)
java -jar target/bookstore-1.0.0.jar --server.port=8081

# 3. Run the 81 checks (terminal 2, from the repository root)
powershell -ExecutionPolicy Bypass -File simple-bookstore/traceability-tests.ps1
```

The app uses an in-memory database, so a fresh start gives clean data. The script can be run again on the same server. It removes the rows it adds in Part 1, but the cart and order from Part 2 stay until the server restarts.

---

## 6. Limits of this evidence

| Limit | Detail |
|-------|--------|
| H2 only | The checks ran against H2. The SQL in `DatabaseDesign.md` says it is H2 and PostgreSQL compatible, but I did not run the app on PostgreSQL. |
| Schema comes from the entities | The app builds its tables from the Java entities (`ddl-auto=create-drop`), not from the SQL in `DatabaseDesign.md`. That is why a live comparison is needed, and why it found the mismatches above. |
| Some expectations are written in the script | Columns, primary keys, foreign keys, endpoints and JSON shapes are read from the Markdown files. The unique rules, the three CHECK rules and the sample values (298.00, 447.00, 5 books) are written in the script from the same documents. |
| Test data changes | The script writes temporary rows through the H2 console, which the app enables. In production, the console should be off (see the Known gaps in the README). |
| No automated unit tests | `simple-bookstore/` has no `@SpringBootTest` tests. The script is the test. |
| Not the same app as `backend/` | These 81 checks cover the simplified design only. The 40 checks in [`API_TEST_REPORT.md`](API_TEST_REPORT.md) cover the larger app. The two apps have different tables and endpoints. |
