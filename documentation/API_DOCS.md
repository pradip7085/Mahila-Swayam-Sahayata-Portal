# REST API Documentation — Mahila Swayam Sahayata Portal

Base URL: `http://localhost:8080/api`

All responses wrap payloads in a uniform envelope:
```json
{
  "success": true,
  "message": "...",
  "data": { ... },
  "timestamp": "2026-12-07T12:00:00"
}
```

## Authentication (`/api/auth`)
- `POST /api/auth/register` — Public Customer registration
- `POST /api/shg/register` — Public Self-Help Group registration (initial status: `PENDING`)
- `POST /api/auth/login` — Authenticate and receive JWT Bearer token
- `POST /api/auth/logout` — Client session logout acknowledgement
- `POST /api/auth/forgot-password` — Generate 30-minute password reset token
- `POST /api/auth/reset-password` — Reset password using valid token

## Public Catalog & Directory
- `GET /api/health` — Service health check
- `GET /api/products` — Browse approved products (`search`, `categoryId`, `shgId`, `minPrice`, `maxPrice`, `sortBy`, `page`, `size`)
- `GET /api/products/{id}` — Product details
- `GET /api/categories` — Active categories (EN & MR)
- `GET /api/shgs/directory` — Verified SHG directory (optional `?district=...`)
- `GET /api/shgs/directory/{id}` — Public verified SHG details
- `GET /api/reviews/product/{productId}` — Product reviews

## Customer (`/api/customers`, `/api/cart`, `/api/orders`, `/api/reviews`)
- `GET /api/customers/profile` & `PUT /api/customers/profile`
- `GET / POST /api/customers/addresses`, `PUT / DELETE /api/customers/addresses/{id}`
- `GET /api/cart`, `POST /api/cart/items`, `PUT /api/cart/items/{id}`, `DELETE /api/cart/items/{id}`, `DELETE /api/cart`
- `POST /api/orders` — Checkout from persistent cart (COD / ONLINE)
- `GET /api/orders/my-orders` — Customer order history
- `GET /api/orders/{id}` & `GET /api/orders/track/{orderNumber}`
- `PUT /api/orders/{id}/cancel` — Cancel `PLACED` or `CONFIRMED` order & restore inventory
- `POST /api/orders/{id}/verify-payment` — HMAC-SHA256 Razorpay payment signature verification
- `POST /api/reviews/product/{productId}` — Submit or update review

## Self-Help Group (`/api/shg`) — `ROLE_SHG`
- `GET /api/shg/dashboard` — KPIs, revenue, monthly sales, best-selling products
- `GET / PUT /api/shg/profile` — View verification status & update group details
- `GET / POST /api/shg/members`, `PUT / DELETE /api/shg/members/{id}`
- `GET / POST /api/shg/products`, `PUT / DELETE /api/shg/products/{id}`
- `POST /api/shg/products/{id}/images` — Multipart image upload (max 5 MB)
- `POST /api/shg/upload` — Upload SHG logo or verification document
- `GET /api/shg/orders` & `PUT /api/shg/orders/{id}/status`

## Administrator (`/api/admin`) — `ROLE_ADMIN`
- `GET /api/admin/dashboard` — Platform metrics & monthly revenue
- `GET /api/admin/users` & `PUT /api/admin/users/{id}/status`
- `GET /api/admin/shgs` & `PUT /api/admin/shgs/{id}/approve|reject|suspend`
- `GET /api/admin/products` & `GET /api/admin/products/pending`
- `PUT /api/admin/products/{id}/approve|reject`
- `GET / POST /api/admin/categories` & `PUT /api/admin/categories/{id}`
- `GET /api/admin/orders` & `GET /api/admin/transactions`

## Notifications (`/api/notifications`)
- `GET /api/notifications`, `GET /api/notifications/unread-count`, `PUT /api/notifications/{id}/read`
