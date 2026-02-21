# Order Management System

**Naveen Palakurthi**

Full-stack **Order Management / E-commerce** application with role-based access for **Customers**, **Admins**, and **Delivery Agents**. React + TypeScript frontend (`productproject`) and Spring Boot + MongoDB backend (`ordermanagement`).

---

## Repository structure

```
IMS1231_Naveen_Palakurthi/
├── productproject/                    # Frontend
│   ├── src/
│   │   ├── api/
│   │   │   ├── axiosInstance.ts       # Axios base URL + auth header
│   │   │   ├── authApi.ts
│   │   │   ├── productApi.ts
│   │   │   ├── orderApi.ts
│   │   │   ├── cartApi.ts
│   │   │   ├── customerApi.ts
│   │   │   └── agentApi.ts
│   │   ├── components/
│   │   │   ├── Navbar/
│   │   │   ├── ProductCard/
│   │   │   ├── CartItem/
│   │   │   ├── ProfileMenu/
│   │   │   └── ProtectedRoute.tsx
│   │   ├── context/
│   │   │   ├── AuthContext.tsx
│   │   │   ├── CartContext.tsx
│   │   │   └── CartReducer.ts
│   │   ├── hooks/
│   │   │   ├── useCart.ts
│   │   │   ├── useProducts.ts
│   │   │   ├── useOrders.ts
│   │   │   └── useDebounce.ts
│   │   ├── pages/
│   │   │   ├── LoginPage/
│   │   │   ├── RegisterPage/
│   │   │   ├── ProductsPage/
│   │   │   ├── ProductDetailsPage/
│   │   │   ├── CartPage/
│   │   │   ├── OrdersPage/
│   │   │   ├── OrderDetailsPage/
│   │   │   ├── AdminPage/             # AdminDashboard, AdminProducts, AdminOrders
│   │   │   ├── DeliveryAgentPage/
│   │   │   └── ProfilePage/
│   │   ├── routes/
│   │   │   └── router.tsx
│   │   └── types/
│   │       └── type.ts
│   ├── package.json
│   └── vite.config.ts
├── ordermanagement/                   # Backend
│   ├── src/main/java/com/example/ordermanagement/
│   │   ├── controller/                # Auth, Product, Order, Cart, Customer, DeliveryBoy
│   │   ├── service/
│   │   ├── repository/
│   │   ├── model/                     # Product, Order, Cart, Customer, Admin, DeliveryBoy
│   │   │   └── enums/                 # Role, OrderStatus, PaymentType, DeliveryBoyStatus
│   │   ├── dto/                       # *dto/*RequestDto, *ResponseDto per entity
│   │   ├── mapper/                    # MapStruct mappers
│   │   ├── security/                  # JwtUtil, JwtAuthFilter, CustomUserDetailsService
│   │   ├── config/                    # SecurityConfig, WebConfig, PasswordConfig
│   │   └── exceptionhandler/          # GlobalExceptionHandler + domain exceptions
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
└── README.md
```

---

## Tech stack

| Layer     | Technologies |
|----------|---------------|
| **Frontend** | React 19, Vite 7, TypeScript 5.9, React Router 7, Axios, React Icons |
| **Backend**  | Spring Boot 3.5.9, Java 21, Spring Security, JWT (jjwt 0.12.3), Lombok, MapStruct |
| **Database** | MongoDB (Spring Data MongoDB) |
| **API docs** | SpringDoc OpenAPI (Swagger UI) |
| **Build**    | Maven (backend), npm (frontend) |

---

## Prerequisites

- **Node.js** (v18+) and **npm**
- **Java 21** and **Maven 3.x** (or use `./mvnw` in `ordermanagement`)
- **MongoDB** — app expects:
  - Host: `localhost`, port: **27016**
  - Database: `orderManagement`
  - Auth: `root` / `rootpassword` (config in `ordermanagement/src/main/resources/application.properties`)

---

## Getting started

### 1. MongoDB

Backend connects to:  
`mongodb://root:rootpassword@localhost:27016/orderManagement?authSource=admin`

Example with Docker:

```bash
docker run -d --name mongodb -p 27016:27017 \
  -e MONGO_INITDB_ROOT_USERNAME=root \
  -e MONGO_INITDB_ROOT_PASSWORD=rootpassword \
  mongo:latest
```

### 2. Backend (`ordermanagement`)

```bash
cd ordermanagement
./mvnw spring-boot:run
```

- Server: **http://localhost:8080**
- Swagger UI: **http://localhost:8080/swagger-ui**

### 3. Frontend (`productproject`)

```bash
cd productproject
npm install
npm run dev
```

- App: **http://localhost:5173** (or the port Vite shows)

The frontend uses `http://localhost:8080` as the API base (see `productproject/src/api/axiosInstance.ts`). Start the backend before using login, cart, or orders.

---

## Frontend scripts

| Command           | Description              |
|-------------------|--------------------------|
| `npm run dev`     | Start Vite dev server    |
| `npm run build`   | `tsc -b` then Vite build |
| `npm run preview` | Serve production build   |
| `npm run lint`    | Run ESLint               |

---

## Application routes (frontend)

| Path | Access | Page |
|------|--------|------|
| `/` | All | Login |
| `/register` | All | Register (customer / delivery / admin) |
| `/home` | Customer, Admin | Products list |
| `/product/:id` | Customer, Admin | Product details |
| `/cart` | Customer | Cart |
| `/orders` | Customer, Admin, Delivery Agent | Orders list |
| `/orders/:orderId` | Customer, Admin, Delivery Agent | Order details |
| `/admin` | Admin | Admin layout (Dashboard / Products / Orders) |
| `/agent` | Delivery Agent | Assigned orders |
| `/profile` | Customer, Delivery Agent | Profile |

---

## Features

- **Auth & roles**  
  Register and login as **Customer**, **Delivery Agent**, or **Admin**. JWT in `Authorization: Bearer <token>`. Routes guarded by role in `ProtectedRoute`.

- **Customer**  
  Browse products, product detail, add to cart, update quantity, checkout (COD / Card / UPI), view orders and order details, cancel/return, profile.

- **Admin**  
  Dashboard, product CRUD and bulk add, order list, assign delivery agent, pack/ship orders.

- **Delivery Agent**  
  View assigned orders, ship/deliver, update status, profile.

- **Order flow**  
  Statuses: `PLACED` → `PACKED` → `SHIPPED` → `DELIVERED`; also `CANCELLED`, `RETURNED`.

---

## Backend API (base path)

| Path | Description |
|------|-------------|
| `/auth` | Register (customer, delivery-boy, admin), login |
| `/product` | Product CRUD, bulk create, get by ID |
| `/customer` | Customer CRUD, get by ID/email |
| `/cart` | Get cart by customerId, add/update item |
| `/order` | Create order, get by ID/customerId, checkout (all or single), assign agent, orders by deliveryBoyId |
| `/agent` | Delivery agent CRUD, list active agents |

Authenticated endpoints use header: `Authorization: Bearer <token>`.

---

## Configuration

- **Backend:** `ordermanagement/src/main/resources/application.properties`  
  - `spring.data.mongodb.uri`, `server.port` (8080), `jwt.secret`, `jwt.expiration`, `springdoc.swagger-ui.path`

- **Frontend:** `productproject/src/api/axiosInstance.ts`  
  - `baseURL` (default `http://localhost:8080`)

---

## Backend tests and quality

- Run tests: `./mvnw test` or `mvn test`
- JaCoCo coverage is configured; controllers, DTOs, mappers, model, config, exceptionhandler, security are excluded (see `pom.xml`).
- Sonar: `sonar-maven-plugin` is present for analysis.

---

## .gitignore (summary)

- **ordermanagement:** `target/`, `.idea/`, `.vscode/`, IDE and Maven artifacts.
- **productproject:** `node_modules/`, `dist/`, `.vscode/`, `.idea/`, logs, local env files.

---

**Author:** Naveen Palakurthi
