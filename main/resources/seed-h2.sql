-- Seed data for H2 demo profile (MYSQL compatibility mode)
-- 1. Coffee categories ordered by display priority
INSERT INTO categories (id, name, description, display_order, created_at, updated_at) VALUES
(1, 'Single Origin', 'Traceable micro-lot beans harvested from a single region or farm, highlighting terroir.', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Signature Blends', 'Balanced multi-origin roasts crafted for daily espresso and milk beverages.', 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Decaf & Low-Caf', 'Swiss Water and sugarcane EA decaffeinated coffees with full sweetness and body.', 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Seasonal Reserve', 'Limited-release competition and experimental fermentation lots.', 4, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 2. Standard bag weight lookup options
INSERT INTO bag_sizes (id, label, weight_grams, created_at, updated_at) VALUES
(1, '250g', 250, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, '500g', 500, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, '1kg', 1000, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 3. Grind preparation profiles with recommended brewers
INSERT INTO grind_options (id, name, recommended_brewer, created_at, updated_at) VALUES
(1, 'Whole Bean', 'Home Grinders & Commercial Hoppers', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Espresso', 'Pump Espresso Machines & Moka Pot', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Pour Over', 'V60, Chemex, Kalita Wave & Drip', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'French Press', 'French Press & Cold Brew Steep', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 4. Master coffee bean catalog items
INSERT INTO products (id, sku, name, origin_country, roast_level, tasting_notes, description, category_id, active, created_at, updated_at) VALUES
(1, 'BEAN-ETH-001', 'Ethiopia Yirgacheffe Kochere', 'Ethiopia', 'LIGHT', 'Jasmine, Bergamot, White Peach', 'Washed heirloom cherries grown at 1,950 MASL in Kochere. Crisp floral aromatics with a honeyed citrus finish.', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'BEAN-COL-002', 'Colombia Huila Pink Bourbon', 'Colombia', 'MEDIUM_LIGHT', 'Blood Orange, Panela, Red Currant', 'Cultivated by smallholders in San Agustin, Huila. Vibrant stone-fruit acidity balanced by silky caramel sweetness.', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'BEAN-BRA-003', 'Kuala Lumpur Heritage Espresso', 'Brazil & Guatemala', 'MEDIUM_DARK', 'Dark Chocolate, Roasted Hazelnut, Toffee', 'Our flagship house espresso blend combining Mogiana pulped naturals with Antigua washed Bourbon for thick crema.', 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'BEAN-SUM-004', 'Sumatra Mandheling Reserve', 'Indonesia', 'DARK', 'Baker Cocoa, Cedar, Molasses', 'Wet-hulled Aceh highlands coffee roasted deep for heavy syrupy body and low acidity.', 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'BEAN-DEC-005', 'Colombia Cauca EA Decaf', 'Colombia', 'MEDIUM', 'Milk Chocolate, Almond, Dried Fig', 'Naturally decaffeinated using fermented sugarcane ethyl acetate, preserving sweet cocoa richness.', 3, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'BEAN-PAN-006', 'Panama Boquete Geisha Lot #14', 'Panama', 'LIGHT', 'Orange Blossom, Mandarin, Earl Grey', 'Micro-lot natural-process Geisha from Volcan Baru slopes with extraordinary tea-like clarity.', 4, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 5. Purchasable SKU combinations (Product + BagSize + GrindOption) with pricing & stock
INSERT INTO product_variants (id, variant_sku, product_id, bag_size_id, grind_option_id, unit_price, stock_quantity, available, created_at, updated_at) VALUES
(1,  'ETH001-250-WB', 1, 1, 1, 48.00, 32, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2,  'ETH001-250-PO', 1, 1, 3, 48.00, 18, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3,  'ETH001-500-WB', 1, 2, 1, 88.00, 14, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4,  'COL002-250-WB', 2, 1, 1, 52.00, 26, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5,  'COL002-250-PO', 2, 1, 3, 52.00, 12, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6,  'COL002-500-WB', 2, 2, 1, 96.00, 9,  TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7,  'BRA003-250-WB', 3, 1, 1, 42.00, 45, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8,  'BRA003-250-ES', 3, 1, 2, 42.00, 28, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9,  'BRA003-1KG-WB', 3, 3, 1, 148.00, 15, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'SUM004-250-FP', 4, 1, 4, 44.00, 20, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'SUM004-500-WB', 4, 2, 1, 82.00, 6,  TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 'DEC005-250-WB', 5, 1, 1, 46.00, 19, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(13, 'DEC005-250-ES', 5, 1, 2, 46.00, 4,  TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(14, 'PAN006-250-WB', 6, 1, 1, 118.00, 7, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 6. Sample customer profiles covering GOLD, SILVER, and STANDARD loyalty tiers
INSERT INTO customers (id, full_name, email, phone, address_line, city, postal_code, loyalty_tier, created_at, updated_at) VALUES
(1, 'Aiman Hakim', 'aiman.hakim@example.my', '012-3456789', '18 Jalan Hang Kasturi', 'Kuala Lumpur', '50050', 'GOLD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'Mei Ling Tan', 'meiling.tan@example.my', '016-8821940', '42 Lorong Burma', 'George Town', '10050', 'SILVER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'Daniel Raj', 'daniel.raj@example.my', '019-7745210', '7 Jalan SS 15/4', 'Subang Jaya', '47500', 'STANDARD', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'Nurul Aisyah', 'nurul.aisyah@example.my', '013-9102834', '105 Jalan Tun Razak', 'Kuala Lumpur', '50400', 'SILVER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 7. Sample orders illustrating DELIVERED, ROASTING, and PENDING lifecycle states
INSERT INTO orders (id, order_number, customer_id, order_date, status, shipping_address, discount_amount, total_amount, notes, created_at, updated_at) VALUES
(1, 'ORD-2026-1001', 1, CURRENT_TIMESTAMP, 'DELIVERED', '18 Jalan Hang Kasturi, 50050 Kuala Lumpur', 18.40, 165.60, 'Leave parcel at concierge desk.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'ORD-2026-1002', 2, CURRENT_TIMESTAMP, 'ROASTING', '42 Lorong Burma, 10050 George Town', 4.80, 91.20, 'Roast fresh on Tuesday batch.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'ORD-2026-1003', 3, CURRENT_TIMESTAMP, 'PENDING', '7 Jalan SS 15/4, 47500 Subang Jaya', 0.00, 134.00, 'Include brew guide card.', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 8. Order line items with frozen historical unit prices
INSERT INTO order_items (id, order_id, variant_id, quantity, unit_price, created_at, updated_at) VALUES
(1, 1, 1, 2, 48.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 1, 3, 1, 88.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 2, 2, 2, 48.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 3, 8, 1, 42.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 3, 12, 2, 46.00, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- 9. Advance H2 identity sequences past explicitly inserted seed IDs
ALTER TABLE categories ALTER COLUMN id RESTART WITH 10;
ALTER TABLE bag_sizes ALTER COLUMN id RESTART WITH 10;
ALTER TABLE grind_options ALTER COLUMN id RESTART WITH 10;
ALTER TABLE products ALTER COLUMN id RESTART WITH 10;
ALTER TABLE product_variants ALTER COLUMN id RESTART WITH 20;
ALTER TABLE customers ALTER COLUMN id RESTART WITH 10;
ALTER TABLE orders ALTER COLUMN id RESTART WITH 10;
ALTER TABLE order_items ALTER COLUMN id RESTART WITH 10;
