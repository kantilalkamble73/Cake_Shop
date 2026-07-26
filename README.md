# Crumb & Cream — Cake Shop

A full-stack cake-shop application with a polished React storefront, Spring Boot REST API, and PostgreSQL persistence.

## Features

- Browse, search, filter, and sort cakes
- Cart with quantity and stock limits persisted in the browser
- Checkout form, order creation, stock reduction, and order confirmation
- PostgreSQL-backed catalogue, orders, and order items
- Product and order management REST endpoints for an admin client
- Seed data to make the shop useful immediately

## Fastest start (Docker)

With Docker Desktop running:

```bash
docker compose up --build
```

Open `http://localhost:5173`. This starts PostgreSQL, the Spring Boot API, and the storefront together. The first run also seeds the catalogue.

## Run locally

### 1. Start PostgreSQL

Create a database named `cake_shop`:

```sql
CREATE DATABASE cake_shop;
```

You may override connection details using `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Java 17+, PostgreSQL, and Node.js are required; a separate Maven installation is **not** required.

### 2. Start the API

```bash
cd backend
.\mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080/api`.
Maven is bundled through the included Wrapper; it downloads its own small runtime on the first command, so no separate Maven installation is required.

### 3. Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`). Vite proxies `/api` to Spring Boot during development.

## API highlights

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/products?search=&category=&sort=` | Browse catalogue |
| GET | `/api/categories` | List categories |
| POST | `/api/orders` | Place an order |
| GET | `/api/orders/{orderNumber}` | Track an order |
| POST/PUT/DELETE | `/api/products` | Catalogue management |
| PATCH | `/api/orders/{id}/status` | Update fulfilment status |

## Project layout

```
cake-shop/
  backend/    Spring Boot + JPA + PostgreSQL API
  frontend/   React + Vite single-page storefront
```

For production, set `VITE_API_BASE_URL` to the deployed API base (for example `https://api.example.com/api`).
