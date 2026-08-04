# ForeverBloom Backend

REST API backend for the **ForeverBloom** e-commerce application.

- **Java** 21 · **Spring Boot** 3.5 · **Maven** · **MySQL**
- Spring Data JPA · Spring Security · JWT auth · Bean Validation · Lombok · Swagger/OpenAPI

---

## Table of contents

- [Project setup](#project-setup)
- [Running the application](#running-the-application)
- [API overview](#api-overview)
- [Project structure](#project-structure)
- [Configuration](#configuration)

---

## Project setup

### Prerequisites

- **JDK 21** (or newer — the build targets Java 21 via `--release`)
- **Maven 3.9+** (or use the included `mvnw` wrapper)
- **MySQL 8.x** running locally

### 1. Clone / open the project

```bash
cd craftbloom-backend
```

### 2. Configure the database

Create a schema (optional — `createDatabaseIfNotExist=true` will create it):

```sql
CREATE DATABASE IF NOT EXISTS foreverbloom;
```

### 3. Configure application.properties

Edit `src/main/resources/application.properties` and set your MySQL credentials:

```properties
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD:change-me}
```

The JWT secret is a placeholder — **change `jwt.secret` before any non-local use**.
It must be at least 32 characters when the HMAC-SHA256 signing key is derived from it.

### 4. Build

```bash
mvn clean package
```

### 5. Run

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI spec: http://localhost:8080/v3/api-docs

---

## API overview

All responses are wrapped in a consistent envelope unless noted:

```json
{
  "success": true,
  "message": "Login successful",
  "data": { ... },
  "timestamp": "2026-01-01T10:00:00"
}
```

### Authentication

| Method | Endpoint                      | Description                              | Access |
| ------ | ----------------------------- | ---------------------------------------- | ------ |
| POST   | `/api/auth/register`          | Create a user account                    | Public |
| POST   | `/api/auth/login`             | Login, returns a JWT                     | Public |
| GET    | `/api/auth/me`                | Current authenticated user               | User   |
| POST   | `/api/auth/forgot-password`   | Request a password-reset email           | Public |
| POST   | `/api/auth/reset-password`    | Reset the password with a reset token    | Public |

### Products & categories

| Method | Endpoint                             | Description                          | Access |
| ------ | ------------------------------------ | ------------------------------------ | ------ |
| GET    | `/api/products`                      | List active products (filtered, paginated) | Public |
| GET    | `/api/products/featured`             | Featured products                    | Public |
| GET    | `/api/products/new-arrivals`         | Newest products                      | Public |
| GET    | `/api/products/{id}`                 | Get a product                        | Public |
| GET    | `/api/products/category/{id}`        | Products in a category               | Public |
| GET    | `/api/products/search?keyword=`      | Search active products               | Public |
| POST/PUT/DELETE | `/api/products[/{id}]`         | Product CRUD (admin)                 | Admin  |
| GET    | `/api/categories`                    | List active categories               | Public |
| GET    | `/api/categories/{id}`               | Get a category                       | Public |
| GET    | `/api/categories/{id}/products`      | Products in a category               | Public |

Pagination params: `page` (default `0`), `size` (default `10`), `sortBy`, `sortDir`.

### Shopping cart (authenticated)

| Method | Endpoint                   | Description                |
| ------ | -------------------------- | -------------------------- |
| GET    | `/api/cart`                | Get my cart                |
| POST   | `/api/cart/add`            | Add an item                |
| PUT    | `/api/cart/update/{id}`    | Set item quantity          |
| POST   | `/api/cart/increase/{id}`  | Increase quantity by one   |
| POST   | `/api/cart/decrease/{id}`  | Decrease quantity by one   |
| DELETE | `/api/cart/remove/{id}`    | Remove an item             |
| DELETE | `/api/cart/clear`          | Clear the cart             |

### Orders (authenticated)

| Method | Endpoint                     | Description                | Access |
| ------ | ---------------------------- | -------------------------- | ------ |
| POST   | `/api/orders`                | Place an order             | User   |
| GET    | `/api/orders`                | List my orders (paginated) | User   |
| GET    | `/api/orders/{id}`           | Get one of my orders       | User   |
| POST   | `/api/orders/{id}/cancel`    | Cancel an order            | User   |
| PUT    | `/api/orders/{id}/status`    | Update order status        | Admin  |
| DELETE | `/api/orders/{id}`           | Cancel alias               | User   |

### Wishlist (authenticated)

| Method | Endpoint                         | Description                    |
| ------ | -------------------------------- | ------------------------------ |
| GET    | `/api/wishlist`                  | Get my wishlist                |
| POST   | `/api/wishlist/add/{productId}`  | Add a product                  |
| DELETE | `/api/wishlist/remove/{productId}` | Remove a product             |
| POST   | `/api/wishlist/move-to-cart/{productId}` | Move product to cart    |
| GET    | `/api/wishlist/check/{productId}`| Check if product is wished     |

### Payments (authenticated — placeholder simulation)

| Method | Endpoint                      | Description                   |
| ------ | ----------------------------- | ----------------------------- |
| GET    | `/api/payments`               | List my payments              |
| GET    | `/api/payments/order/{id}`    | Payment for one of my orders  |
| PUT    | `/api/payments/order/{id}`    | Simulate a payment status     |

### Reviews

| Method | Endpoint                        | Description                | Access |
| ------ | ------------------------------- | -------------------------- | ------ |
| GET    | `/api/reviews/product/{id}`     | Reviews for a product      | Public |
| GET    | `/api/reviews/product/{id}/rating` | Average rating + count  | Public |
| POST   | `/api/reviews`                  | Add a review               | User   |
| PUT    | `/api/reviews/{id}`             | Update my review           | User   |
| DELETE | `/api/reviews/{id}`             | Delete my review           | User   |

### Addresses (authenticated)

| Method | Endpoint                 | Description        |
| ------ | ------------------------ | ------------------ |
| GET    | `/api/addresses`         | List my addresses  |
| POST   | `/api/addresses`         | Save an address    |
| PUT    | `/api/addresses/{id}`    | Update an address  |
| DELETE | `/api/addresses/{id}`    | Delete an address  |

### Coupons

| Method | Endpoint                              | Description                          | Access |
| ------ | ------------------------------------- | ------------------------------------ | ------ |
| GET    | `/api/coupons`                        | List active coupons                  | Public |
| GET    | `/api/coupons/validate?code=&orderAmount=` | Validate a coupon                | Public |

### Admin (ROLE_ADMIN)

| Method | Endpoint                            | Description                  |
| ------ | ----------------------------------- | ---------------------------- |
| GET    | `/api/admin/dashboard`              | Dashboard metrics            |
| GET    | `/api/admin/stats`                  | Detailed statistics          |
| GET    | `/api/admin/revenue`                | Revenue summary              |
| GET    | `/api/admin/users`                  | List all users               |
| GET    | `/api/admin/users/{id}`             | Get a user                   |
| PATCH  | `/api/admin/users/{id}/role`        | Update user role             |
| PATCH  | `/api/admin/users/{id}/enabled`     | Enable / disable user        |
| POST/PUT/DELETE | `/api/admin/products[/{id}]` | Product CRUD                 |
| POST   | `/api/admin/products/{id}/image`    | Upload product image         |
| POST/PUT/DELETE | `/api/admin/categories[/{id}]` | Category CRUD             |
| GET    | `/api/admin/orders`                 | List all orders              |
| GET    | `/api/admin/orders/{id}`            | Get an order                 |
| PUT/PATCH | `/api/admin/orders/{id}/status` | Update order status          |
| POST/PUT/DELETE | `/api/admin/coupons[/{id}]` | Coupon CRUD                |

> The full request/response DTO for every endpoint is listed in [`PROJECT_STATUS.md`](PROJECT_STATUS.md).

### Authentication flow

1. `POST /api/auth/register` (public) or `POST /api/auth/login` → returns a JWT.
2. Send the token on every protected request:

```http
Authorization: Bearer <token>
```

3. Admin endpoints additionally require `ROLE_ADMIN` on the token.

---

## Project structure

```
com.foreverbloom
├── config        Spring Security chain, CORS, OpenAPI beans
├── controller    REST controllers (auth, products, cart, orders, admin, ...)
├── dto           Request/response records (one package per resource)
├── entity        JPA entities (User, Product, Order, ...)
│   └── enums     RoleName, OrderStatus, PaymentStatus, PaymentMethod, DiscountType
├── repository    Spring Data JPA repositories
├── service       Service interfaces
│   └── impl      Implementations (all modules fully implemented)
├── security      JwtService, JWT filter, user-details service, security helpers
├── exception     Domain exceptions + @RestControllerAdvice global handler
└── util          ApiResponse envelope, DTO mapper, constants
```

---

## Configuration

| Property                          | Description                                             |
| --------------------------------- | ------------------------------------------------------- |
| `spring.datasource.url`           | MySQL JDBC URL                                          |
| `spring.datasource.username`      | MySQL username                                          |
| `spring.datasource.password`      | MySQL password (defaults to `DB_PASSWORD` env var)      |
| `spring.jpa.hibernate.ddl-auto`   | Schema strategy (`update` by default)                   |
| `jwt.secret`                      | JWT signing secret — **change before production**       |
| `jwt.expiration-ms`               | JWT lifetime in milliseconds (default 24h)              |
| `server.port`                     | Server port (default 8080)                              |

CORS is pre-configured for the React dev server at `http://localhost:5173` — see `CorsConfig`.
