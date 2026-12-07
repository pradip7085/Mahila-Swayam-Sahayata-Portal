# System Architecture — Mahila Swayam Sahayata Portal

## 1. Layered Architecture Overview

The application follows a strict three-tier architecture with clean separation of concerns:

```
React + Vite Frontend (Vercel)
        │  HTTPS + JWT Bearer Token (Axios)
        ▼
Spring Boot 3.x REST API (Render)
  ├── security/      Stateless JWT filter, BCrypt hashing, RBAC
  ├── controller/    Request routing & Bean Validation
  ├── service/       Transactional business logic & inventory locking
  ├── mapper/        Entity <-> DTO conversion (never expose JPA entities)
  ├── repository/    Spring Data JPA + JpaSpecificationExecutor
  └── entity/        16 normalized MySQL 8 entities
        │  JDBC (SSL in prod)
        ▼
MySQL 8 Database (Aiven / Local MySQL 8)
```

## 2. Database Schema (16 Tables)

1. `roles` (`ADMIN`, `SHG`, `CUSTOMER`)
2. `users` (BCrypt password hashes, active status, language preference)
3. `shg_groups` (village, taluka, district, pincode, verification workflow)
4. `shg_members` (roster of women members in each Bachat Gat)
5. `categories` (English & Marathi category names + slug)
6. `products` (pricing, optional discount, stock, approval status)
7. `product_images` (ordered product image URLs)
8. `cart` & `cart_items` (persistent database cart per authenticated user)
9. `addresses` (delivery addresses for Maharashtra and across India)
10. `orders` & `order_items` (unique order numbers, server-verified totals, item snapshots)
11. `payments` (COD + Razorpay-ready provider abstraction & signature verification)
12. `reviews` (1–5 star product ratings, verified purchase badge)
13. `notifications` (in-app workflow alerts for Admin, SHG, and Customer)
14. `password_reset_tokens` (time-bounded single-use reset tokens)

## 3. Core Security & Integrity Controls

- **Zero Client Trust**: Prices, discounts, delivery charges, and totals are always recalculated on the backend inside `@Transactional` blocks using database prices.
- **Pessimistic Stock Locking**: Checkout acquires `PESSIMISTIC_WRITE` row locks (`findByIdForUpdate`) on products before reducing inventory, preventing overselling under concurrent requests.
- **Role & Ownership Guards**:
  - Public cannot register `ADMIN` accounts.
  - Only `VERIFIED` SHGs can list or sell products.
  - All newly created products start in `PENDING` until approved by `ADMIN`.
  - SHGs can only update products and orders belonging to their own group.
