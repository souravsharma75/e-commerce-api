# E-Commerce API

REST API for an online shop: categories, products, users and orders. Built with Spring Boot using a layered architecture (controller, service, repository) with DTOs, validation and centralized error handling.

## Tech stack

Java 21, Spring Boot, Spring Data JPA, Hibernate, MySQL, Maven, Lombok, Bean Validation, springdoc OpenAPI (Swagger UI), BCrypt password hashing

## Run locally

1. Install Java 21 and MySQL, and make sure MySQL is running on `localhost:3306`.
2. Set your database credentials as environment variables:
   - `DB_USERNAME`
   - `DB_PASSWORD`
3. Start the app:
   ```bash
   mvn spring-boot:run
   ```
4. Open the API documentation at `http://localhost:8080/swagger-ui.html`.

The `e_com` database is created automatically on first start, and tables are created by Hibernate.

## Endpoints

### Categories (`/api/categories`)

| Method | Path | Description |
|---|---|---|
| POST | `/api/categories` | Create a category (`409` if the name already exists) |
| GET | `/api/categories` | List all categories |
| GET | `/api/categories/{id}` | Get one category |
| PUT | `/api/categories/{id}` | Update a category |
| DELETE | `/api/categories/{id}` | Delete a category (`409` if it still has products) |

### Products (`/api/products`)

| Method | Path | Description |
|---|---|---|
| POST | `/api/products` | Create a product (the category must exist) |
| GET | `/api/products` | List all products |
| GET | `/api/products/{id}` | Get one product |
| PUT | `/api/products/{id}` | Replace a product |
| PATCH | `/api/products/{id}` | Update only the fields sent |
| DELETE | `/api/products/{id}` | Delete a product |
| GET | `/api/products/search` | Search with paging and sorting |

Search parameters (all optional): `name` (contains, case-insensitive), `categoryId`, `page` (starts at 0), `size` (max 50), `sort` (for example `unitPrice,desc`).

### Users (`/api/users`)

| Method | Path | Description |
|---|---|---|
| POST | `/api/users/register` | Register a customer (`409` if the email is already used) |

Passwords are hashed with BCrypt before they are stored and are never returned. New users always get the `CUSTOMER` role.

### Orders (`/api/orders`)

| Method | Path | Description |
|---|---|---|
| POST | `/api/orders` | Place an order |
| GET | `/api/orders/{orderId}` | Get one order |
| GET | `/api/orders` | List orders, newest first (optional `userId`, `page`, `size`, `sort`) |
| PATCH | `/api/orders/{orderId}/cancel` | Cancel an order |

How orders work:
- The total is calculated on the server. Each order line stores the product name and price at purchase time, so later price changes do not affect old orders.
- Placing an order reduces product stock. If any line fails (unknown product, inactive product, not enough stock), the whole order is rolled back and no stock changes.
- Only orders in `CREATED` status can be cancelled. Cancelling puts the stock back.
- If the same product appears twice in a request, the quantities are added into one line.

## Response format

Every response uses the same envelope.

Success:
```json
{
  "success": true,
  "message": "Product fetched",
  "data": { "id": 1, "name": "Wireless Mouse" },
  "timestamp": "2026-12-23T10:30:00Z"
}
```

Paged lists put the page fields inside `data`:
```json
{
  "success": true,
  "message": "Orders fetched",
  "data": {
    "content": [],
    "pageNumber": 0,
    "pageSize": 10,
    "totalElements": 0,
    "totalPages": 0,
    "last": true
  },
  "timestamp": "2026-12-23T10:30:00Z"
}
```

Error:
```json
{
  "success": false,
  "message": "Product not found with id: 9999",
  "timestamp": "2026-12-23T10:30:00Z"
}
```

Validation errors also include an `errors` map with one message per invalid field.

| Status | When |
|---|---|
| `400` | invalid body, invalid value, or invalid sort field on category, order and user lists |
| `404` | resource not found |
| `409` | conflict: duplicate name or email, category in use, not enough stock, order cannot be cancelled |

## Known limitations

- There is no authentication yet. All endpoints are open, and the order request takes a temporary `userId` instead of reading the user from a login token.
- Two customers buying the last unit at the same moment can both succeed (a lost update on stock). Planned fix: optimistic locking with `@Version`.

## Planned

- Unit tests for the service layer
- Login with JWT and role-based access (admin-only product and category changes)
- Razorpay payment integration
- Customer addresses
