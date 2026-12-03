-- ============================================================================
-- RoastCraft - Online Coffee Bean Store & Management System
-- Course: CSC 1223 Object-Oriented Development (Final Project, Aug 2026)
-- Database: MySQL 8.0+ (Minimum 3NF Normalised Schema)
-- ============================================================================

-- Create the application database with full Unicode (utf8mb4) support
CREATE DATABASE IF NOT EXISTS roastcraft_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Switch active schema context to roastcraft_db
USE roastcraft_db;

-- Drop child tables before parent tables (reverse foreign-key dependency order)
-- so this script can be re-run cleanly without foreign-key constraint errors
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product_variants;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS grind_options;
DROP TABLE IF EXISTS bag_sizes;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS customers;

-- ----------------------------------------------------------------------------
-- 1. CATEGORIES (Product classification & storefront sorting order)
-- ----------------------------------------------------------------------------
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    name VARCHAR(80) NOT NULL UNIQUE,                   -- Unique category name
    description VARCHAR(300) NOT NULL,                  -- Short catalog summary
    display_order INT NOT NULL DEFAULT 0,               -- Sequential UI sort order (1..N)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. BAG SIZES (Normalised 3NF lookup table for coffee packaging weights)
-- ----------------------------------------------------------------------------
CREATE TABLE bag_sizes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    label VARCHAR(30) NOT NULL UNIQUE,                  -- Display label (e.g. '250g', '1kg')
    weight_grams INT NOT NULL,                          -- Numeric weight used for sorting
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Enforce strictly positive packaging weight
    CONSTRAINT chk_bag_weight_positive CHECK (weight_grams > 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. GRIND OPTIONS (Normalised 3NF lookup table for grind profiles & brewers)
-- ----------------------------------------------------------------------------
CREATE TABLE grind_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    name VARCHAR(50) NOT NULL UNIQUE,                   -- Grind type (e.g. 'Whole Bean')
    recommended_brewer VARCHAR(120) NOT NULL,           -- Compatible brewing hardware guide
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. PRODUCTS (Master coffee bean catalog items; pricing/stock live on variants)
-- ----------------------------------------------------------------------------
CREATE TABLE products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    sku VARCHAR(30) NOT NULL UNIQUE,                    -- Unique master product code
    name VARCHAR(120) NOT NULL,                         -- Commercial bean title
    origin_country VARCHAR(80) NOT NULL,                -- Growing country/region
    roast_level VARCHAR(20) NOT NULL,                   -- Maps to RoastLevel Java enum
    tasting_notes VARCHAR(250) NOT NULL,                -- Comma-separated flavor descriptors
    description VARCHAR(1000) NOT NULL,                 -- Detailed lot narrative
    category_id BIGINT NOT NULL,                        -- Foreign key -> categories(id)
    active BOOLEAN NOT NULL DEFAULT TRUE,               -- Storefront visibility flag
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Prevent deleting a category while products still belong to it
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES categories(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    -- Restrict roast_level strings to valid RoastLevel enum names
    CONSTRAINT chk_product_roast CHECK (roast_level IN ('LIGHT', 'MEDIUM_LIGHT', 'MEDIUM', 'MEDIUM_DARK', 'DARK'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. PRODUCT VARIANTS (Normalised SKU pairing Product + Bag Size + Grind)
-- ----------------------------------------------------------------------------
CREATE TABLE product_variants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    variant_sku VARCHAR(45) NOT NULL UNIQUE,            -- Unique purchasable SKU
    product_id BIGINT NOT NULL,                         -- Foreign key -> products(id)
    bag_size_id BIGINT NOT NULL,                        -- Foreign key -> bag_sizes(id)
    grind_option_id BIGINT NOT NULL,                    -- Foreign key -> grind_options(id)
    unit_price DECIMAL(10, 2) NOT NULL,                 -- Exact currency price per bag
    stock_quantity INT NOT NULL DEFAULT 0,              -- Current inventory count
    available BOOLEAN NOT NULL DEFAULT TRUE,            -- Purchase toggle independent of stock
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Prevent deleting parent product or lookup attributes referenced by a variant
    CONSTRAINT fk_variant_product FOREIGN KEY (product_id) REFERENCES products(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_variant_bag_size FOREIGN KEY (bag_size_id) REFERENCES bag_sizes(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_variant_grind FOREIGN KEY (grind_option_id) REFERENCES grind_options(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    -- Prevent duplicate SKUs for the exact same product + bag size + grind combination
    CONSTRAINT uq_product_size_grind UNIQUE (product_id, bag_size_id, grind_option_id),
    CONSTRAINT chk_variant_price CHECK (unit_price > 0),
    CONSTRAINT chk_variant_stock CHECK (stock_quantity >= 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. CUSTOMERS (Registered buyers with contact details and loyalty tier)
-- ----------------------------------------------------------------------------
CREATE TABLE customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    full_name VARCHAR(100) NOT NULL,                    -- Customer full name
    email VARCHAR(150) NOT NULL UNIQUE,                 -- Unique login/contact email
    phone VARCHAR(25) NOT NULL,                         -- Contact phone number
    address_line VARCHAR(200) NOT NULL,                 -- Default street address
    city VARCHAR(80) NOT NULL,                          -- City/locality
    postal_code VARCHAR(20) NOT NULL,                   -- Postal/ZIP code
    loyalty_tier VARCHAR(20) NOT NULL DEFAULT 'STANDARD', -- Maps to LoyaltyTier enum (0%/5%/10%)
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_customer_tier CHECK (loyalty_tier IN ('STANDARD', 'SILVER', 'GOLD'))
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. ORDERS (Order header with lifecycle status & shipping address snapshot)
-- ----------------------------------------------------------------------------
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    order_number VARCHAR(30) NOT NULL UNIQUE,           -- Readable reference (e.g. ORD-2026-1001)
    customer_id BIGINT NOT NULL,                        -- Foreign key -> customers(id)
    order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, -- Order placement timestamp
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',      -- State-machine status (OrderStatus)
    shipping_address VARCHAR(300) NOT NULL,             -- Address snapshot at checkout time
    discount_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00, -- Computed loyalty discount
    total_amount DECIMAL(10, 2) NOT NULL DEFAULT 0.00,  -- Final payable amount after discount
    notes VARCHAR(500),                                 -- Optional delivery/roast notes
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Keep customer records protected while orders reference them
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT chk_order_status CHECK (status IN ('PENDING', 'PAID', 'ROASTING', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    CONSTRAINT chk_order_discount CHECK (discount_amount >= 0),
    CONSTRAINT chk_order_total CHECK (total_amount >= 0)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 8. ORDER ITEMS (Line items referencing Product Variants with price snapshot)
-- ----------------------------------------------------------------------------
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,               -- Surrogate primary key
    order_id BIGINT NOT NULL,                           -- Foreign key -> orders(id)
    variant_id BIGINT NOT NULL,                         -- Foreign key -> product_variants(id)
    quantity INT NOT NULL,                              -- Ordered quantity (>= 1)
    unit_price DECIMAL(10, 2) NOT NULL,                 -- Historical unit price snapshot
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    -- Deleting an order automatically cleans up its child line items (CASCADE);
    -- deleting a variant in order history is blocked (RESTRICT) for auditability
    CONSTRAINT fk_item_order FOREIGN KEY (order_id) REFERENCES orders(id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_item_variant FOREIGN KEY (variant_id) REFERENCES product_variants(id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    -- Ensure at most one row per variant inside the same order (quantities merge instead)
    CONSTRAINT uq_order_variant UNIQUE (order_id, variant_id),
    CONSTRAINT chk_item_qty CHECK (quantity >= 1),
    CONSTRAINT chk_item_price CHECK (unit_price > 0)
) ENGINE=InnoDB;

-- Secondary indexes to speed up storefront filtering, variant lookups, and order queries
CREATE INDEX idx_products_category ON products(category_id);
CREATE INDEX idx_variants_product ON product_variants(product_id);
CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_status ON orders(status);

-- ============================================================================
-- SEED DATA (Initial sample catalog, customers, and orders for immediate use)
-- ============================================================================

-- Seed coffee categories in storefront display order
INSERT INTO categories (id, name, description, display_order) VALUES
(1, 'Single Origin', 'Traceable micro-lot beans harvested from a single region or farm, highlighting terroir.', 1),
(2, 'Signature Blends', 'Balanced multi-origin roasts crafted for daily espresso and milk beverages.', 2),
(3, 'Decaf & Low-Caf', 'Swiss Water and sugarcane EA decaffeinated coffees with full sweetness and body.', 3),
(4, 'Seasonal Reserve', 'Limited-release competition and experimental fermentation lots.', 4);

-- Seed available bag weight options
INSERT INTO bag_sizes (id, label, weight_grams) VALUES
(1, '250g', 250),
(2, '500g', 500),
(3, '1kg', 1000);

-- Seed supported coffee grind preparations
INSERT INTO grind_options (id, name, recommended_brewer) VALUES
(1, 'Whole Bean', 'Home Grinders & Commercial Hoppers'),
(2, 'Espresso', 'Pump Espresso Machines & Moka Pot'),
(3, 'Pour Over', 'V60, Chemex, Kalita Wave & Drip'),
(4, 'French Press', 'French Press & Cold Brew Steep');

-- Seed 6 flagship coffee bean products across categories and roast levels
INSERT INTO products (id, sku, name, origin_country, roast_level, tasting_notes, description, category_id, active) VALUES
(1, 'BEAN-ETH-001', 'Ethiopia Yirgacheffe Kochere', 'Ethiopia', 'LIGHT', 'Jasmine, Bergamot, White Peach', 'Washed heirloom cherries grown at 1,950 MASL in Kochere. Crisp floral aromatics with a honeyed citrus finish.', 1, TRUE),
(2, 'BEAN-COL-002', 'Colombia Huila Pink Bourbon', 'Colombia', 'MEDIUM_LIGHT', 'Blood Orange, Panela, Red Currant', 'Cultivated by smallholders in San Agustin, Huila. Vibrant stone-fruit acidity balanced by silky caramel sweetness.', 1, TRUE),
(3, 'BEAN-BRA-003', 'Kuala Lumpur Heritage Espresso', 'Brazil & Guatemala', 'MEDIUM_DARK', 'Dark Chocolate, Roasted Hazelnut, Toffee', 'Our flagship house espresso blend combining Mogiana pulped naturals with Antigua washed Bourbon for thick crema.', 2, TRUE),
(4, 'BEAN-SUM-004', 'Sumatra Mandheling Reserve', 'Indonesia', 'DARK', 'Baker Cocoa, Cedar, Molasses', 'Wet-hulled Aceh highlands coffee roasted deep for heavy syrupy body and low acidity.', 2, TRUE),
(5, 'BEAN-DEC-005', 'Colombia Cauca EA Decaf', 'Colombia', 'MEDIUM', 'Milk Chocolate, Almond, Dried Fig', 'Naturally decaffeinated using fermented sugarcane ethyl acetate, preserving sweet cocoa richness.', 3, TRUE),
(6, 'BEAN-PAN-006', 'Panama Boquete Geisha Lot #14', 'Panama', 'LIGHT', 'Orange Blossom, Mandarin, Earl Grey', 'Micro-lot natural-process Geisha from Volcan Baru slopes with extraordinary tea-like clarity.', 4, TRUE);

-- Seed 14 purchasable SKU variants with initial inventory (some <= 8 to trigger low-stock alerts)
INSERT INTO product_variants (id, variant_sku, product_id, bag_size_id, grind_option_id, unit_price, stock_quantity, available) VALUES
(1,  'ETH001-250-WB', 1, 1, 1, 48.00, 32, TRUE),
(2,  'ETH001-250-PO', 1, 1, 3, 48.00, 18, TRUE),
(3,  'ETH001-500-WB', 1, 2, 1, 88.00, 14, TRUE),
(4,  'COL002-250-WB', 2, 1, 1, 52.00, 26, TRUE),
(5,  'COL002-250-PO', 2, 1, 3, 52.00, 12, TRUE),
(6,  'COL002-500-WB', 2, 2, 1, 96.00, 9,  TRUE),
(7,  'BRA003-250-WB', 3, 1, 1, 42.00, 45, TRUE),
(8,  'BRA003-250-ES', 3, 1, 2, 42.00, 28, TRUE),
(9,  'BRA003-1KG-WB', 3, 3, 1, 148.00, 15, TRUE),
(10, 'SUM004-250-FP', 4, 1, 4, 44.00, 20, TRUE),
(11, 'SUM004-500-WB', 4, 2, 1, 82.00, 6,  TRUE),
(12, 'DEC005-250-WB', 5, 1, 1, 46.00, 19, TRUE),
(13, 'DEC005-250-ES', 5, 1, 2, 46.00, 4,  TRUE),
(14, 'PAN006-250-WB', 6, 1, 1, 118.00, 7, TRUE);

-- Seed 4 sample customers spanning GOLD (10%), SILVER (5%), and STANDARD (0%) loyalty tiers
INSERT INTO customers (id, full_name, email, phone, address_line, city, postal_code, loyalty_tier) VALUES
(1, 'Aiman Hakim', 'aiman.hakim@example.my', '012-3456789', '18 Jalan Hang Kasturi', 'Kuala Lumpur', '50050', 'GOLD'),
(2, 'Mei Ling Tan', 'meiling.tan@example.my', '016-8821940', '42 Lorong Burma', 'George Town', '10050', 'SILVER'),
(3, 'Daniel Raj', 'daniel.raj@example.my', '019-7745210', '7 Jalan SS 15/4', 'Subang Jaya', '47500', 'STANDARD'),
(4, 'Nurul Aisyah', 'nurul.aisyah@example.my', '013-9102834', '105 Jalan Tun Razak', 'Kuala Lumpur', '50400', 'SILVER');

-- Seed 3 sample orders showing loyalty discount calculation across DELIVERED, ROASTING, and PENDING states
INSERT INTO orders (id, order_number, customer_id, order_date, status, shipping_address, discount_amount, total_amount, notes) VALUES
(1, 'ORD-2026-1001', 1, '2026-11-25 10:15:00', 'DELIVERED', '18 Jalan Hang Kasturi, 50050 Kuala Lumpur', 18.40, 165.60, 'Leave parcel at concierge desk.'),
(2, 'ORD-2026-1002', 2, '2026-11-27 14:30:00', 'ROASTING', '42 Lorong Burma, 10050 George Town', 4.80, 91.20, 'Roast fresh on Tuesday batch.'),
(3, 'ORD-2026-1003', 3, '2026-11-29 09:45:00', 'PENDING', '7 Jalan SS 15/4, 47500 Subang Jaya', 0.00, 134.00, 'Include brew guide card.');

-- Seed line items corresponding to the 3 sample orders above
INSERT INTO order_items (id, order_id, variant_id, quantity, unit_price) VALUES
(1, 1, 1, 2, 48.00),
(2, 1, 3, 1, 88.00),
(3, 2, 2, 2, 48.00),
(4, 3, 8, 1, 42.00),
(5, 3, 12, 2, 46.00);
