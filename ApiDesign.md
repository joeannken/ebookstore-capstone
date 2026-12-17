# E-Bookstore: REST API Specification

Based on the wireframes, [`Architecture.md`](Architecture.md) and [`DatabaseDesign.md`](DatabaseDesign.md). It lists the **11 endpoints** needed for the journey browse → details → cart → checkout → payment → confirmation. It has no authentication, user, admin or notification APIs.

**Base URL:** `http://localhost:8080`  **Format:** JSON (`Content-Type: application/json`)  **Currency:** ₹, as decimals (for example `149.00`)

Field names match the columns in `DatabaseDesign.md`, written in camelCase.

---

## 1. Object shapes used in the tables

| Object | Fields |
|--------|--------|
| **Product** | `productId`, `title`, `author`, `isbn`, `description`, `category`, `brand`, `price`, `stockQuantity`, `coverImageUrl` |
| **CartItem** | `cartItemId`, `productId`, `title`, `coverImageUrl`, `quantity`, `unitPrice`, `lineTotal` |
| **Cart** | `cartId`, `status`, `items` (list of CartItem), `totalAmount` |
| **Address** | `recipientName`, `streetAddress`, `city`, `state`, `postalCode`, `phone` |
| **Payment** | `paymentId`, `paymentMethod`, `amount`, `status`, `transactionId`, `paymentDate` |
| **Order** | `orderId`, `orderNumber`, `cartId`, `status`, `totalAmount`, `shippingAddress` (Address), `items` (list of CartItem), `payment` (Payment or `null`), `orderDate` |
| **Error** | `status`, `message` |

`lineTotal` = `quantity × unitPrice`. `totalAmount` is the sum of the line totals. Both are calculated, not stored.

---

## 2. Product Catalog

| HTTP Method | Endpoint | Request Body | Response Body | Purpose |
|-------------|----------|--------------|---------------|---------|
| GET | `/api/products` | None. Optional query params: `category`, `brand`, `q` (title or author search) | `200` `[Product, ...]` | Browse the catalogue and filter it by category, brand or search text. |
| GET | `/api/products/{productId}` | None | `200` `Product`<br>`404` Error if not found | Show the book details page. |
| GET | `/api/products/filters` | None | `200` `{"categories":["Technology","Business"],"brands":["O'Reilly","Manning"]}` | Fill the category and brand filter lists on the catalogue page. |

---

## 3. Shopping Cart

| HTTP Method | Endpoint | Request Body | Response Body | Purpose |
|-------------|----------|--------------|---------------|---------|
| POST | `/api/carts` | None | `201` `Cart` (empty, `status` `ACTIVE`) | Create a new cart. The frontend stores the returned `cartId`. |
| GET | `/api/carts/{cartId}` | None | `200` `Cart`<br>`404` Error if not found | View the cart with lines and total. |
| POST | `/api/carts/{cartId}/items` | `{"productId":1,"quantity":2}` | `200` `Cart`<br>`400` invalid quantity<br>`404` product or cart not found<br>`409` not enough stock or cart already checked out | Add a book. If the book is already in the cart, its quantity increases. |
| PUT | `/api/carts/{cartId}/items/{cartItemId}` | `{"quantity":3}` | `200` `Cart`<br>`400` quantity below 1<br>`404` item not found<br>`409` not enough stock | Change the quantity of one line. |
| DELETE | `/api/carts/{cartId}/items/{cartItemId}` | None | `200` `Cart` (updated)<br>`404` item not found | Remove one line from the cart. |

---

## 4. Checkout

| HTTP Method | Endpoint | Request Body | Response Body | Purpose |
|-------------|----------|--------------|---------------|---------|
| POST | `/api/orders` | `{"cartId":1,"shippingAddress":{"recipientName":"Asha Rao","streetAddress":"12 MG Road","city":"Bengaluru","state":"Karnataka","postalCode":"560001","phone":"9876543210"}}` | `201` `Order` with `status` `PENDING` and `payment` `null`<br>`400` empty cart or missing address field<br>`404` cart not found<br>`409` out of stock, cart already checked out, or an order already exists for this cart | Validate the cart, stock and address, then create the order and show the order summary before payment. |

---

## 5. Payment

| HTTP Method | Endpoint | Request Body | Response Body | Purpose |
|-------------|----------|--------------|---------------|---------|
| POST | `/api/orders/{orderId}/payment` | `{"paymentMethod":"CREDIT_CARD","cardHolderName":"Asha Rao","cardNumber":"4111111111111111","expiry":"12/28","cvv":"123"}`<br>`paymentMethod` is `CREDIT_CARD` or `DEBIT_CARD` | `201` `Order` with `status` `CONFIRMED` and `payment` filled in (`status` `SUCCESS`)<br>`400` invalid method or card fields<br>`402` Error `Payment declined`, order stays `PENDING` and can be retried<br>`404` order not found<br>`409` order already paid | Pay for the order. On success the order is confirmed, stock is reduced and the cart is marked `CHECKED_OUT`. |

The card fields are used by the mock gateway and are **never saved**. Only the method, amount, status and transaction ID are stored.

---

## 6. Order Confirmation

| HTTP Method | Endpoint | Request Body | Response Body | Purpose |
|-------------|----------|--------------|---------------|---------|
| GET | `/api/orders/{orderId}` | None | `200` `Order` (with `items`, `shippingAddress` and `payment`)<br>`404` Error if not found | Show the purchase confirmation: order number, books, amount paid and delivery address. |

---

## 7. Example responses

**Add to cart:** `POST /api/carts/1/items` with `{"productId":1,"quantity":2}`
```json
{
  "cartId": 1,
  "status": "ACTIVE",
  "items": [
    {
      "cartItemId": 1,
      "productId": 1,
      "title": "The Joy of Minimalism",
      "coverImageUrl": "https://example.com/joy.jpg",
      "quantity": 2,
      "unitPrice": 149.00,
      "lineTotal": 298.00
    }
  ],
  "totalAmount": 298.00
}
```

**Payment success:** `POST /api/orders/1/payment`
```json
{
  "orderId": 1,
  "orderNumber": "ORD-2026-00001",
  "cartId": 1,
  "status": "CONFIRMED",
  "totalAmount": 298.00,
  "shippingAddress": {
    "recipientName": "Asha Rao",
    "streetAddress": "12 MG Road",
    "city": "Bengaluru",
    "state": "Karnataka",
    "postalCode": "560001",
    "phone": "9876543210"
  },
  "items": [ { "cartItemId": 1, "productId": 1, "title": "The Joy of Minimalism", "quantity": 2, "unitPrice": 149.00, "lineTotal": 298.00 } ],
  "payment": {
    "paymentId": 1,
    "paymentMethod": "CREDIT_CARD",
    "amount": 298.00,
    "status": "SUCCESS",
    "transactionId": "TXN-8F3A21",
    "paymentDate": "2026-12-17T10:15:00"
  },
  "orderDate": "2026-12-17T10:14:30"
}
```

**Error:** any failed call
```json
{ "status": 409, "message": "Not enough stock for 'The Joy of Minimalism'. Available: 1" }
```

---

## 8. Status codes

| Code | Meaning | Used when |
|------|---------|-----------|
| 200 | OK | Successful read or update |
| 201 | Created | A cart, order or payment was created |
| 400 | Bad Request | Missing or invalid input |
| 402 | Payment Required | The mock gateway declined the payment |
| 404 | Not Found | Product, cart, item or order does not exist |
| 409 | Conflict | Stock shortage, or the cart or order is in the wrong state |

---

## 9. How the endpoints map to the user journey

| Journey step | Wireframe | Endpoint |
|--------------|-----------|----------|
| Browse and filter | Catalogue page | `GET /api/products/filters`, `GET /api/products` |
| View details | Product page | `GET /api/products/{productId}` |
| Add to cart | Product page | `POST /api/carts`, `POST /api/carts/{cartId}/items` |
| View and edit cart | Cart | `GET`, `PUT`, `DELETE` on `/api/carts/{cartId}...` |
| Checkout | Payment & Purchase | `POST /api/orders` |
| Pay | Payment screen | `POST /api/orders/{orderId}/payment` |
| Confirmation | Purchase confirmation | `GET /api/orders/{orderId}` |

---

## 10. Design notes

1. **Why 11 endpoints.** Each one is used by a step in the journey. There are no list-orders, cancel or delete-cart endpoints, because the journey does not need them.
2. **Checkout and payment are separate calls.** Checkout creates a `PENDING` order. Payment confirms it. This matches the two wireframes: Payment & Purchase and the Payment screen.
3. **Failed payments are not saved.** `Payment.order_id` is unique in the database, so a saved failed payment would block a retry. A declined payment returns `402`, nothing is saved, and the user calls the same payment endpoint again. The `FAILED` values in the `status` columns of `DatabaseDesign.md` are therefore unused here.
4. **One order per cart.** `Order.cart_id` is unique, so calling `POST /api/orders` twice for one cart returns `409`. The frontend should keep the `orderId` it gets back.
5. **No account.** The `cartId` and `orderId` are the only handles. Anyone who knows an ID can read that cart or order, which is acceptable only because authentication is out of scope.
6. **Stock** is checked when items are added and again at checkout and payment. It is reduced only when payment succeeds.
7. **Differences from the earlier files.** [`Architecture.md`](Architecture.md) sketched `/api/books` paths, a cart passed as `/api/cart/{cartId}` and a single checkout call that also took payment. This file replaces those with the paths above. The backend currently running in `backend/` is the larger first version, with login, gift points and recommendations, and it does not match this specification.
