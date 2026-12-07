# Mahila Swayam Sahayata Portal (महिला स्वयं सहाय्यता पोर्टल)

A full-stack, bilingual (**English + Marathi / मराठी**) e-commerce and Self-Help Group management platform empowering rural women **Mahila Bachat Gats** across Maharashtra, India.

## Key Capabilities

- **3 Role-Based Workflows**: `CUSTOMER`, `SHG` (Women Self-Help Group), and `ADMIN` secured with Spring Security, Stateless JWT tokens, and BCrypt password hashing.
- **Customer Experience**: Browse/search/filter/sort handmade products, persistent database shopping cart, saved Maharashtra delivery addresses, Cash on Delivery (COD) checkout, Razorpay-ready online payment signature verification, live order tracking timeline, eligible order cancellation, and verified-purchase reviews.
- **SHG Management**: Self-Help Group onboarding (admin-verified before selling), member roster management, product & image uploads, inventory control, order status fulfillment (`PLACED` → `DELIVERED`), and sales/best-seller reports.
- **Administrator Governance**: Platform KPI dashboard, SHG verification (approve/reject/suspend with reasons), product approval queue, bilingual category management, user account control, order monitoring, and payment transaction ledger.
- **Bilingual UI (EN / मराठी)**: Instant navbar language switcher across navigation, forms, categories, and product labels.

## Technology Stack

- **Frontend**: React 18, Vite 5, Bootstrap 5, Bootstrap Icons, Custom CSS, Axios, React Router 6, React Context API, Vitest + React Testing Library
- **Backend**: Java 17, Spring Boot 3.3.5, Spring Security, JJWT 0.12.6, Spring Data JPA / Hibernate, Bean Validation, JUnit 5, Mockito
- **Database**: MySQL 8 (16 normalized tables; H2 MySQL-mode for isolated integration testing)

## Project Structure

```
mahila-swayam-sahayata-portal/
├── backend/              # Spring Boot 3.x REST API (com.mahila.portal.*)
├── frontend/             # React + Vite SPA
├── database/             # MySQL 8 schema.sql and seed.sql
├── documentation/        # ARCHITECTURE.md, API_DOCS.md, DEPLOYMENT.md
├── .env.example          # Environment variable template
├── render.yaml           # Render backend deployment blueprint
└── README.md
```

## Local Setup Guide

### 1. Database Setup (MySQL 8)

Run the schema and seed scripts in MySQL Workbench or CLI:

```sql
SOURCE database/schema.sql;
SOURCE database/seed.sql;
```

### 2. Backend Setup (Spring Boot)

1. Copy `.env.example` or `backend/.env.example` and configure `DB_PASSWORD`, `DB_USERNAME`, and `JWT_SECRET`.
2. Start the API:

```bash
cd backend
mvn spring-boot:run
```

The backend listens on `http://localhost:8080`.
> Note: On first boot against an empty schema in `dev` profile, `DataInitializer` automatically seeds roles, categories, and demo accounts.

### 3. Frontend Setup (React + Vite)

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Open `http://localhost:5173`. Vite automatically proxies `/api` and `/uploads` to `http://localhost:8080`.

## Demo Accounts (Development Seed)

All seeded development accounts use password: `Password@123` (hashed via BCrypt). Change immediately outside local development.

| Role | Email | Notes |
| --- | --- | --- |
| **ADMIN** | `admin@mahilaportal.in` | Full platform governance |
| **SHG (Verified)** | `savitribai.shg@mahilaportal.in` | Savitribai Phule Mahila Bachat Gat (Satara) |
| **SHG (Verified)** | `annapurna.shg@mahilaportal.in` | Annapurna Grameen Mahila Bachat Gat (Kolhapur) |
| **SHG (Pending)** | `jijau.shg@mahilaportal.in` | Pending admin approval |
| **CUSTOMER** | `priya.customer@mahilaportal.in` | Customer with Pune address & sample order |

## Running Automated Tests

### Backend (JUnit 5 + Mockito + MockMvc Integration)
```bash
cd backend
mvn test
```

### Frontend (Vitest + React Testing Library)
```bash
cd frontend
npm test
npm run build
```

## Documentation

- [Architecture Overview](documentation/ARCHITECTURE.md)
- [REST API Reference](documentation/API_DOCS.md)
- [Cloud Deployment Guide (Vercel + Render + Aiven)](documentation/DEPLOYMENT.md)
