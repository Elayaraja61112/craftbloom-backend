# Project Status

Status of the **ForeverBloom Backend** (Spring Boot 3.5 / Java 21 / MySQL) as of **2026-08-02**.

## Build

```
BUILD SUCCESS   (mvn clean install -B, 118 source files)
Artifact: target/craftbloom-backend-0.0.1-SNAPSHOT.jar
```

No tests are present yet (`src/test` is empty). The project compiles cleanly and installs to the local Maven repository.

## What is implemented

| Module | Notes |
| ------ | ----- |
| Authentication & JWT | Register, login, `GET /me`, password reset (token + expiry + email). BCrypt, stateless sessions, role-based access. |
| Security | `SecurityConfig` (whitelist `/api/auth/**`, swagger; `/api/admin/**` requires ROLE_ADMIN; everything else authenticated). Disabled users are rejected. |
| Products | Paginated/filtered catalogue, featured, new arrivals, search, category browse, admin CRUD, Cloudinary image upload. |
| Categories | Public list/read, admin CRUD (soft delete via `active`). |
| Cart | 1:1 user cart, line items with unique (cart, product), quantity increase/decrease/update, clear, totals. |
| Wishlist | Add/remove/check/move-to-cart, unique (user, product). |
| Addresses | User-scoped saved addresses with default-address handling. |
| Orders | Place order (coupon + shipping + stock), my orders (paginated), order by id, cancel (restores stock), admin status update + EDD, delivered email. |
| Payments | Placeholder gateway simulation: PENDING record created with the order; status can be updated by the owner. Transaction IDs are placeholders. |
| Reviews | One review per user+product (DB unique + service guard), paginated list, average rating, update/delete ownership-scoped. |
| Coupons | PERCENTAGE/FIXED, min-order/max-discount/usage-limit/date-window rules, validation response includes computed discount, admin CRUD (delete = soft). |
| Admin | Dashboard/stats/revenue (live DB queries), user management (role, enable/disable with self-guards), product/category/coupon CRUD, order status. |
| Email | HTML templates for registration, order confirmation, order delivered, password reset. Non-fatal on failure; can be disabled. |
| Cloudinary | `ImageUploadService` (5 MB limit, image/* content types, folder `foreverbloom/products`). |
| Swagger/OpenAPI | `springdoc` at `/swagger-ui.html` + `/v3/api-docs` with Bearer auth scheme. |

## Full API reference

Envelope: every response is `{ "success", "message", "data", "timestamp" }`.
Access: **Public** · **User** (any authenticated user) · **Admin** (ROLE_ADMIN).

### Auth — `/api/auth`
| Method | Endpoint | Access | Request body | Response `data` |
| ------ | -------- | ------ | ------------ | --------------- |
| POST | `/api/auth/register` | Public | `RegisterRequest` | `AuthResponse` (token + user) |
| POST | `/api/auth/login` | Public | `LoginRequest` | `AuthResponse` (token + user) |
| GET | `/api/auth/me` | User | – | `UserResponse` |
| POST | `/api/auth/forgot-password` | Public | `ForgotPasswordRequest` | `Void` |
| POST | `/api/auth/reset-password` | Public | `ResetPasswordRequest` | `Void` |

### Products — `/api/products`
| Method | Endpoint | Access | Query params | Response `data` |
| ------ | -------- | ------ | ------------ | --------------- |
| GET | `/api/products` | Public | `categoryId, keyword, minPrice, maxPrice, featured, inStock, page, size, sortBy, sortDir` | `Page<ProductResponse>` |
| GET | `/api/products/featured` | Public | `page, size, sortBy, sortDir` | `Page<ProductResponse>` |
| GET | `/api/products/new-arrivals` | Public | `page, size` | `Page<ProductResponse>` |
| GET | `/api/products/{productId}` | Public | – | `ProductResponse` |
| GET | `/api/products/category/{categoryId}` | Public | `page, size, sortBy, sortDir` | `Page<ProductResponse>` |
| GET | `/api/products/search` | Public | `keyword, page, size, sortBy, sortDir` | `Page<ProductResponse>` |
| POST | `/api/products` | Admin | `ProductRequest` | `ProductResponse` |
| PUT | `/api/products/{productId}` | Admin | `ProductRequest` | `ProductResponse` |
| DELETE | `/api/products/{productId}` | Admin | – | 204 |

### Categories — `/api/categories`
| Method | Endpoint | Access | Request body / params | Response `data` |
| ------ | -------- | ------ | --------------------- | --------------- |
| GET | `/api/categories` | Public | – | `List<CategoryResponse>` |
| GET | `/api/categories/{categoryId}` | Public | – | `CategoryResponse` |
| GET | `/api/categories/{categoryId}/products` | Public | `page, size, sortBy, sortDir` | `Page<ProductResponse>` |
| POST | `/api/categories` | Admin | `CategoryRequest` | `CategoryResponse` |
| PUT | `/api/categories/{categoryId}` | Admin | `CategoryRequest` | `CategoryResponse` |
| DELETE | `/api/categories/{categoryId}` | Admin | – | 204 |

### Cart — `/api/cart` (all User)
| Method | Endpoint | Request body | Response `data` |
| ------ | -------- | ------------ | --------------- |
| GET | `/api/cart` | – | `CartResponse` |
| POST | `/api/cart/add` | `CartItemRequest` | `CartResponse` |
| PUT | `/api/cart/update/{cartItemId}` | `UpdateCartItemRequest` | `CartResponse` |
| POST | `/api/cart/increase/{cartItemId}` | – | `CartResponse` |
| POST | `/api/cart/decrease/{cartItemId}` | – | `CartResponse` |
| DELETE | `/api/cart/remove/{cartItemId}` | – | 204 |
| DELETE | `/api/cart/clear` | – | 204 |

### Wishlist — `/api/wishlist` (all User)
| Method | Endpoint | Response `data` |
| ------ | -------- | --------------- |
| GET | `/api/wishlist` | `List<WishlistResponse>` |
| POST | `/api/wishlist/add/{productId}` | `WishlistResponse` |
| DELETE | `/api/wishlist/remove/{productId}` | 204 |
| POST | `/api/wishlist/move-to-cart/{productId}` | `CartResponse` |
| GET | `/api/wishlist/check/{productId}` | `Boolean` |

### Addresses — `/api/addresses` (all User)
| Method | Endpoint | Request body | Response `data` |
| ------ | -------- | ------------ | --------------- |
| GET | `/api/addresses` | – | `List<AddressResponse>` |
| POST | `/api/addresses` | `AddressRequest` | `AddressResponse` |
| PUT | `/api/addresses/{addressId}` | `AddressRequest` | `AddressResponse` |
| DELETE | `/api/addresses/{addressId}` | – | `Void` |

### Orders — `/api/orders`
| Method | Endpoint | Access | Request body / params | Response `data` |
| ------ | -------- | ------ | --------------------- | --------------- |
| POST | `/api/orders` | User | `OrderRequest` (addressId, couponCode, paymentMethod, items) | `OrderResponse` |
| GET | `/api/orders` | User | `page, size` | `Page<OrderResponse>` |
| GET | `/api/orders/{orderId}` | User | – | `OrderResponse` |
| POST | `/api/orders/{orderId}/cancel` | User | – | `OrderResponse` |
| PUT | `/api/orders/{orderId}/status` | Admin | `OrderStatusRequest` | `OrderResponse` |
| DELETE | `/api/orders/{orderId}` | User | – | 204 (cancel alias) |

### Payments — `/api/payments` (all User)
| Method | Endpoint | Request body | Response `data` |
| ------ | -------- | ------------ | --------------- |
| GET | `/api/payments` | – | `List<PaymentResponse>` |
| GET | `/api/payments/order/{orderId}` | – | `PaymentResponse` |
| POST | `/api/payments/order/{orderId}/verify` | `RazorpayVerificationRequest` | `PaymentResponse` |

### Reviews — `/api/reviews`
| Method | Endpoint | Access | Request body / params | Response `data` |
| ------ | -------- | ------ | --------------------- | --------------- |
| GET | `/api/reviews/product/{productId}` | Public | `page, size` | `Page<ReviewResponse>` |
| GET | `/api/reviews/product/{productId}/rating` | Public | – | `ProductRatingResponse` |
| POST | `/api/reviews` | User | `ReviewRequest` | `ReviewResponse` |
| PUT | `/api/reviews/{reviewId}` | User | `ReviewRequest` | `ReviewResponse` |
| DELETE | `/api/reviews/{reviewId}` | User | – | `Void` |

### Coupons — `/api/coupons`
| Method | Endpoint | Access | Request body / params | Response `data` |
| ------ | -------- | ------ | --------------------- | --------------- |
| GET | `/api/coupons` | Public | – | `List<CouponResponse>` |
| GET | `/api/coupons/validate` | Public | `code, orderAmount` | `CouponValidationResponse` |

### Admin — `/api/admin` (all Admin)
| Method | Endpoint | Request body / params | Response `data` |
| ------ | -------- | --------------------- | --------------- |
| GET | `/api/admin/dashboard` | – | `DashboardResponse` |
| GET | `/api/admin/stats` | – | `AdminStatsResponse` |
| GET | `/api/admin/revenue` | – | `RevenueResponse` |
| GET | `/api/admin/users` | `page, size` | `Page<UserResponse>` |
| GET | `/api/admin/users/{userId}` | – | `UserResponse` |
| PATCH | `/api/admin/users/{userId}/role` | `roleName` | `UserResponse` |
| PATCH | `/api/admin/users/{userId}/enabled` | `enabled` | `UserResponse` |
| GET | `/api/admin/products` | `page, size` | `Page<ProductResponse>` |
| POST | `/api/admin/products` | `ProductRequest` | `ProductResponse` |
| PUT | `/api/admin/products/{productId}` | `ProductRequest` | `ProductResponse` |
| POST | `/api/admin/products/{productId}/image` | multipart `file` | `ProductResponse` |
| DELETE | `/api/admin/products/{productId}` | – | `Void` |
| POST | `/api/admin/categories` | `CategoryRequest` | `CategoryResponse` |
| PUT | `/api/admin/categories/{categoryId}` | `CategoryRequest` | `CategoryResponse` |
| DELETE | `/api/admin/categories/{categoryId}` | – | `Void` |
| GET | `/api/admin/orders` | `page, size` | `Page<OrderResponse>` |
| GET | `/api/admin/orders/{orderId}` | – | `OrderResponse` |
| PUT/PATCH | `/api/admin/orders/{orderId}/status` | `OrderStatusRequest` | `OrderResponse` |
| POST | `/api/admin/coupons` | `CouponRequest` | `CouponResponse` |
| PUT | `/api/admin/coupons/{couponId}` | `CouponRequest` | `CouponResponse` |
| DELETE | `/api/admin/coupons/{couponId}` | – | `Void` |

## Configuration

`src/main/resources/application.properties`. Values that read env vars:

| Env var | Default | Purpose |
| ------- | ------- | ------- |
| `DB_PASSWORD` | `change-me` | MySQL password |
| `CLOUDINARY_CLOUD_NAME` / `CLOUDINARY_API_KEY` / `CLOUDINARY_API_SECRET` | `change-me` | Cloudinary credentials |
| `MAIL_HOST` / `MAIL_PORT` / `MAIL_USERNAME` / `MAIL_PASSWORD` | gmail placeholders | SMTP settings |
| `EMAIL_ENABLED` | `true` | Toggle transactional email |
| `MAIL_FROM` | `no-reply@foreverbloom.com` | Sender address |
| `FRONTEND_BASE_URL` | `http://localhost:5173` | Password-reset link base |

Other notable settings: `jwt.secret` (required — no default, startup fails if unset; ≥ 32 chars), `jwt.expiration-ms` (24 h), `jwt.refresh-expiration-ms` (7 d), `app.cors.allowed-origins` (`http://localhost:5173`), multipart max 5 MB.

## Known limitations

- **Payment gateway is a simulation.** Order creation returns a locally-generated Razorpay order reference (no HTTP call to the gateway), but payment *completion* is gate-kept: clients can no longer set payment status directly — `POST /api/payments/order/{orderId}/verify` requires a valid Razorpay HMAC-SHA256 signature, and COD is marked paid only via admin order confirmation (DELIVERED).
- **Order status transitions are not strictly validated.** `updateOrderStatus` allows any target status; only CANCELLED/DELIVERED are locked from further changes.
- **Email is best-effort.** Failures are logged, never thrown; the app boots without SMTP. `EMAIL_ENABLED=false` disables sending.
- **Coupon "delete" is a soft delete** (`active = false`); the row is retained.
- **Cloudinary requires real credentials** to upload images; until then, `POST /api/admin/products/{id}/image` will fail.
- **Product write endpoints** exist both under `/api/products` (via `@PreAuthorize`) and `/api/admin/products` — both are ADMIN-only, but the duplication is redundant.
- **No tests** exist yet.
- README API tables were stale; this document supersedes them (README updated in the same pass).

## Suggested improvements

1. Real payment integration (Razorpay orders + webhooks) instead of the simulation.
2. Strict order status transition machine (e.g. SHIPPED → DELIVERED, no skips).
3. Unit + integration tests (Spring Boot Test + Testcontainers or H2).
4. `spring.jpa.hibernate.ddl-auto` → `validate` + Flyway migrations in production.
5. Deduplicate admin product/category CRUD (keep `/api/admin/**` only).
6. Rate limiting on `/api/auth/login` and `/api/auth/forgot-password`; password strength policy.
7. Redis caching for product listings / dashboard stats; search via Elasticsearch if needed.
8. Audit log for admin actions; PII handling review.
