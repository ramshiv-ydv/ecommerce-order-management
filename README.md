# E-Commerce Order Management System

A production-style **RESTful backend API** for an e-commerce platform, built with **Java, Spring Boot, Spring Security (JWT), Spring Data JPA, and MySQL**. Supports product catalog management, category-based browsing, stock-aware order placement, and role-based access control for Admins and Customers.

---

## Features

- **JWT-based Authentication & Authorization** — stateless login/register, role-based access (`ADMIN`, `CUSTOMER`)
- **Product Catalog** — CRUD operations, search/filter by name, category, and price range, with pagination & sorting
- **Category Management** — organize products under categories (`One-to-Many` relationship)
- **Order Management** — place orders with multiple items, server-side total calculation, and **real-time stock validation** (rejects orders if stock is insufficient)
- **Inventory Control** — stock automatically decreases on order placement and is restored on cancellation
- **Order Status Workflow** — `PLACED → SHIPPED → DELIVERED` with validation rules (e.g., a `DELIVERED` order cannot be cancelled)
- **Ownership-based Authorization** — customers can only view/cancel their own orders; admins can manage all orders
- **DTO Layer with Validation** — request/response objects decoupled from entities, with field-level validation (`@NotBlank`, `@Positive`, `@Email`, etc.)
- **Centralized Exception Handling** — consistent JSON error responses via `@RestControllerAdvice`
- **API Documentation** — Swagger/OpenAPI UI with built-in JWT bearer-token authorization
- **Lombok** — reduced boilerplate across entities and DTOs

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT (jjwt) |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL |
| Build Tool | Maven |
| Docs | Springdoc OpenAPI (Swagger UI) |
| Utilities | Lombok |
| Testing | Postman |
| IDE | IntelliJ IDEA |
| Version Control | Git & GitHub |

---

## Entity-Relationship Overview

```
User (1) ────── (1) Address
User (1) ────── (M) Order
Order (1) ────── (M) OrderItem ────── (M...1) Product
Category (1) ────── (M) Product
```

- `User` ⇄ `Address` — **One-to-One**
- `User` ⇄ `Order` — **One-to-Many**
- `Order` ⇄ `OrderItem` — **One-to-Many** (composition — cascade + orphan removal)
- `OrderItem` ⇄ `Product` — **Many-to-One**
- `Category` ⇄ `Product` — **One-to-Many**

---

## Project Structure

```
src/main/java/com/ramshiv/ecommerce
├── config/          → SecurityConfig, OpenApiConfig
├── security/         → JwtUtil, JwtAuthenticationFilter, CustomUserDetailsService
├── entity/            → User, Address, Category, Product, Order, OrderItem, Role, OrderStatus
├── repository/     → Spring Data JPA repositories
├── dto/                → Request/Response objects with validation
├── exception/     → Custom exceptions + GlobalExceptionHandler
├── service/          → Business logic layer
└── controller/     → REST controllers
```

---

## Getting Started

### Prerequisites
- JDK 21
- Maven (or use the IntelliJ-bundled Maven)
- MySQL Server running locally

### Setup

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd ecommerce-order-management
   ```

2. **Configure the database** — open `src/main/resources/application.properties` and update:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_mysql_password
   ```
   The database `ecommerce_db` will be created automatically on first run (`createDatabaseIfNotExist=true`).

3. **Open in IntelliJ IDEA**
   - `File → Open` → select the `ecommerce-order-management` folder
   - IntelliJ will auto-detect the `pom.xml` and import it as a Maven project
   - Let Maven download dependencies

4. **Run the application**
   - Run `EcommerceApplication.java`, or `mvn spring-boot:run`
   - Server starts at `http://localhost:8080`

5. **Explore the API**
   - Swagger UI: `http://localhost:8080/swagger-ui.html`

### Making a user an ADMIN

By design, every new registration defaults to the `CUSTOMER` role (this mirrors how real applications work — admin accounts aren't self-service). To test admin-only endpoints, register a user normally, then manually update their role in MySQL:

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'your_email@example.com';
```

Log in again after the update to get a fresh token with the `ADMIN` role.

---

## API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register a new customer |
| POST | `/api/auth/login` | Public | Login and receive JWT |
| GET | `/api/products` | Public | Search/filter products (paginated) |
| GET | `/api/products/{id}` | Public | Get product by ID |
| POST | `/api/products` | Admin | Create a product |
| PUT | `/api/products/{id}` | Admin | Update a product |
| DELETE | `/api/products/{id}` | Admin | Delete a product |
| GET | `/api/categories` | Public | List all categories |
| POST | `/api/categories` | Admin | Create a category |
| POST | `/api/orders` | Customer | Place an order |
| GET | `/api/orders/my` | Authenticated | View my own orders |
| GET | `/api/orders/{id}` | Authenticated | View a specific order (ownership enforced) |
| GET | `/api/orders` | Admin | View all orders |
| PATCH | `/api/orders/{id}/status` | Admin | Update order status |
| DELETE | `/api/orders/{id}` | Authenticated | Cancel an order (restocks items) |

---

## Testing

A ready-to-import **Postman collection** (`postman_collection.json`) is included at the project root, covering Auth, Products, Categories, and Orders. Import it into Postman, set the `baseUrl` variable, and after logging in, paste the returned token into the `token` variable to test protected endpoints.

---

## Author

**Ram Shiv** — Java Backend Developer (Fresher)
