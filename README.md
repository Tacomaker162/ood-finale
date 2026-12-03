# RoastCraft — Online Coffee Bean Store & Management System

**Course:** CSC 1223 Object-Oriented Development (Final Project — August 2026 Session)  
**Technology Stack:** Spring Boot 4.1.2 (Java 25), Spring Web MVC, Thymeleaf, Spring Data JPA (Hibernate), MySQL 8.0, H2 (Demo & Test Profile)

---

## 1. Key Features Implemented

### Customer Storefront (`/store`)
- **Coffee Bean Catalog**: Filter beans by Category, Roast Level, or keyword (name, origin, tasting notes).
- **Interactive Variant Selector**: Choose Bag Size (`250g`, `500g`, `1kg`) and Grind Option (`Whole Bean`, `Espresso`, `Pour Over`, `French Press`) with dynamic price, SKU, brewer guidance, and live stock availability.
- **Session Shopping Bag & Checkout**: Add, update quantity, remove items, select customer account, auto-fill delivery address, apply Loyalty Tier discounts (`Standard 0%`, `Silver 5%`, `Gold 10%`), deduct stock atomically, and view an order receipt.

### Roastery Management Console (`/admin`)
- **Executive Dashboard (`/admin`)**: Live KPIs (Active Revenue, Total Orders, Pending/Roasting count, Products, SKUs, Customers), Low-Stock Alerts, and Recent Orders.
- **Full CRUD Modules**:
  - **Categories** (`/admin/categories`)
  - **Coffee Bean Products** (`/admin/products`)
  - **Product Variants — Bag Sizes & Grind SKUs** (`/admin/variants`)
  - **Bag Sizes & Grind Options Reference Tables** (`/admin/attributes`)
  - **Customers** (`/admin/customers`)
  - **Orders & Order Items** (`/admin/orders` and `/admin/orders/{id}` — create orders, transition statuses with state-machine validation, edit shipping/notes, add/update/delete line items with automatic stock reconciliation, and cancel/delete orders).

---

## 2. Project Structure

```text
ood finale/
├── database/
│   └── coffee_bean_store.sql        # MySQL 8.0 3NF DDL + Seed Data
├── docs/
│   └── ARCHITECTURE.md              # System Architecture, OOP Design & 3NF ERD
├── pom.xml                          # Maven dependencies & Spring Boot build
├── README.md                        # Setup & execution guide
└── src/
    ├── main/
    │   ├── java/com/mckl/roastcraft/
    │   │   ├── RoastCraftApplication.java
    │   │   ├── controller/          # MVC Controllers & GlobalModelAttributes
    │   │   ├── dto/                 # Form & Cart DTOs with Bean Validation
    │   │   ├── exception/           # Domain Exception Hierarchy & @ControllerAdvice
    │   │   ├── model/               # BaseEntity, Domain Entities, Contracts, Enums
    │   │   ├── repository/          # Spring Data JPA Repositories with JOIN FETCH
    │   │   └── service/             # AbstractCrudService, Business Services & Pricing Strategy
    │   └── resources/
    │       ├── application.properties
    │       ├── application-demo.properties
    │       ├── seed-h2.sql
    │       ├── static/css/styles.css
    │       ├── static/js/app.js
    │       └── templates/           # Thymeleaf Storefront, Admin & Error Views
    └── test/
        ├── java/com/mckl/roastcraft/RoastCraftApplicationTests.java
        └── resources/application-test.properties
```

---

## 3. Setup & Run Instructions

### Prerequisites
- **Java JDK 25+** (verified on JDK 26.0.2.1)
- **Apache Maven 3.9+** (or `mvnd` / bundled `mvn`)
- **MySQL 8.0+** (for production MySQL mode)

### Option A: Run with MySQL 8.0 (Recommended Production Setup)
1. Start your MySQL 8.0 server (port `3306`).
2. Execute the database script to create the `roastcraft_db` schema and seed sample data:
   ```bash
   mysql -u root -p < database/coffee_bean_store.sql
   ```
3. Update `src/main/resources/application.properties` if your MySQL username or password differs from `root` / empty password:
   ```properties
   spring.datasource.username=root
   spring.datasource.password=your_password
   ```
4. Build and start the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
5. Open your browser at:
   - Storefront: `http://localhost:8080/store`
   - Management Console: `http://localhost:8080/admin`

### Option B: Instant Local Demo Mode (H2 In-Memory MySQL Mode)
To evaluate the application immediately without configuring a local MySQL instance:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

### Running Automated Tests
```bash
mvn test
```
