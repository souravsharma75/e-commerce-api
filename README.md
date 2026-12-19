# E-Commerce API

REST API for managing products and categories, built with Spring Boot using a layered architecture (controller, service, repository).

## Tech stack

Java 21, Spring Boot, Spring Data JPA, Hibernate, MySQL, Maven, Lombok, Bean Validation

## Run locally

1. Install Java 21 and MySQL, and make sure MySQL is running on `localhost:3306`.
2. Set your database credentials as environment variables:
   - `DB_USERNAME`
   - `DB_PASSWORD`
3. Start the app:
   ```bash
   mvn spring-boot:run
   ```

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

## Response format

Every response uses the same envelope.

Success:
```json
{
  "success": true,
  "message": "Product fetched",
  "data": { "id": 1, "name": "Wireless Mouse" },
  "timestamp": "2026-12-19T10:30:00Z"
}
```

Error:
```json
{
  "success": false,
  "message": "Product not found with id: 9999",
  "timestamp": "2026-12-19T10:30:00Z"
}
```

Validation errors also include an `errors` map with one message per invalid field.