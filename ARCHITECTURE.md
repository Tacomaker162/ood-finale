# System Architecture & Database Design — RoastCraft

## 1. MVC Architectural Overview

RoastCraft follows a layered **Model-View-Controller (MVC)** architecture built on Spring Boot:

```text
+-----------------------------------------------------------------------+
|                           VIEW (Thymeleaf)                            |
|  store/catalog, product-detail, cart, receipt | admin/* | error/error |
+-----------------------------------+-----------------------------------+
                                    | HTTP Requests / Form Submissions
                                    v
+-----------------------------------------------------------------------+
|                       CONTROLLER LAYER (Web MVC)                      |
|  HomeController, StoreController, CategoryController, ProductController|
|  VariantController, AttributeController, CustomerController,           |
|  OrderController, GlobalExceptionHandler (@ControllerAdvice)           |
+-----------------------------------+-----------------------------------+
                                    | Validated DTOs & Domain Commands
                                    v
+-----------------------------------------------------------------------+
|                        SERVICE LAYER (Business Logic)                 |
|  AbstractCrudService<T,ID,R>, OrderService, CartService,              |
|  PricingContext -> StandardPricingStrategy / LoyaltyPricingStrategy   |
+-----------------------------------+-----------------------------------+
                                    | JPA Repositories (JOIN FETCH)
                                    v
+-----------------------------------------------------------------------+
|                    MODEL & DATA ACCESS (JPA / MySQL)                  |
|  BaseEntity, Category, BagSize, GrindOption, Product, ProductVariant, |
|  Customer, Order, OrderItem  --->  MySQL 8.0 (roastcraft_db, 3NF)     |
+-----------------------------------------------------------------------+
```

---

## 2. Object-Oriented Programming (OOP) Design

1. **Abstraction & Inheritance**:
   - `BaseEntity` (`@MappedSuperclass`) abstracts surrogate identity (`id`), audit timestamps (`createdAt`, `updatedAt`), JPA lifecycle hooks (`@PrePersist`, `@PreUpdate`), and an abstract `getDisplayLabel()` method implemented polymorphically by every entity.
   - `AbstractCrudService<T, ID, R>` implements the generic `CrudService<T, ID>` interface using the **Template Method** pattern (`validateBeforeSave`, `validateBeforeDelete`) so subclasses inherit consistent CRUD behavior without code duplication.
   - `RoastCraftException` serves as the abstract base for domain-specific exceptions (`ResourceNotFoundException`, `DuplicateResourceException`, `InsufficientStockException`, `BusinessRuleException`).
2. **Interfaces & Polymorphism**:
   - `ProductVariant` implements both `Priceable` and `StockManaged`.
   - `PricingStrategy` defines `calculateDiscount(BigDecimal, Customer)` implemented by `StandardPricingStrategy` and `LoyaltyPricingStrategy` (**Strategy Pattern**), selected dynamically via `PricingContext`.
3. **Encapsulation & Rich Domain Behavior**:
   - Inventory mutations are encapsulated in `ProductVariant.deductStock(int)` and `ProductVariant.restoreStock(int)` to prevent negative stock invariants.
   - Order lifecycle transitions are encapsulated in `OrderStatus.canTransitionTo(OrderStatus)` (**State Machine**), invoked by `Order.transitionStatus(OrderStatus)`.
   - `Order.addItem` and `Order.removeItem` preserve bidirectional JPA consistency and recalculate totals cleanly.

---

## 3. Normalised Database Schema (3NF) & ERD

```mermaid
erDiagram
    CATEGORIES ||--o{ PRODUCTS : classifies
    PRODUCTS ||--o{ PRODUCT_VARIANTS : has_variants
    BAG_SIZES ||--o{ PRODUCT_VARIANTS : packages
    GRIND_OPTIONS ||--o{ PRODUCT_VARIANTS : grinds
    CUSTOMERS ||--o{ ORDERS : places
    ORDERS ||--|{ ORDER_ITEMS : contains
    PRODUCT_VARIANTS ||--o{ ORDER_ITEMS : ordered_as

    CATEGORIES {
        bigint id PK
        varchar name UK
        varchar description
        int display_order
    }
    BAG_SIZES {
        bigint id PK
        varchar label UK
        int weight_grams
    }
    GRIND_OPTIONS {
        bigint id PK
        varchar name UK
        varchar recommended_brewer
    }
    PRODUCTS {
        bigint id PK
        varchar sku UK
        varchar name
        varchar origin_country
        varchar roast_level
        varchar tasting_notes
        varchar description
        bigint category_id FK
        boolean active
    }
    PRODUCT_VARIANTS {
        bigint id PK
        varchar variant_sku UK
        bigint product_id FK
        bigint bag_size_id FK
        bigint grind_option_id FK
        decimal unit_price
        int stock_quantity
        boolean available
    }
    CUSTOMERS {
        bigint id PK
        varchar full_name
        varchar email UK
        varchar phone
        varchar address_line
        varchar city
        varchar postal_code
        varchar loyalty_tier
    }
    ORDERS {
        bigint id PK
        varchar order_number UK
        bigint customer_id FK
        timestamp order_date
        varchar status
        varchar shipping_address
        decimal discount_amount
        decimal total_amount
        varchar notes
    }
    ORDER_ITEMS {
        bigint id PK
        bigint order_id FK
        bigint variant_id FK
        int quantity
        decimal unit_price
    }
```

### 3NF Justification
- **1NF (First Normal Form)**: All columns store atomic values; multi-valued bag sizes and grind options are separated from `products` into `product_variants` rather than comma-separated strings.
- **2NF (Second Normal Form)**: Every table uses a single primary key (`id`) and non-key attributes depend on the full primary key (e.g., `unit_price` and `stock_quantity` depend on the exact `(product_id, bag_size_id, grind_option_id)` combination in `product_variants`).
- **3NF (Third Normal Form)**: All transitive dependencies are eliminated:
  - Category descriptions reside solely in `categories` (referenced via `category_id`).
  - Bag weights (`weight_grams`) reside solely in `bag_sizes`.
  - Recommended brewers reside solely in `grind_options`.
  - `order_items.unit_price` and `orders.shipping_address` intentionally capture historical point-in-time transaction snapshots so future catalog edits do not corrupt historical invoices.

---

## 4. Validation & Error Handling
- **Input Validation**: Jakarta Bean Validation annotations (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Pattern`, `@DecimalMin`, `@Min`, `@Max`) validate all form DTOs and entities, displaying field-level feedback directly in Thymeleaf views.
- **Domain & Database Integrity**: Service hooks check duplicate SKUs/emails/names and block deletion of records referenced by child tables or order history. `GlobalExceptionHandler` (`@ControllerAdvice`) intercepts domain, HTTP 404, and SQL constraint errors and renders a clean user-friendly error view.
