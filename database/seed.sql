-- ============================================================================
-- MAHILA SWAYAM SAHAYATA PORTAL (महिला स्वयं सहाय्यता पोर्टल)
-- Sample Seed Data for Demonstration (Rural Maharashtra, India)
-- Note: Default demo password for sample accounts (BCrypt hash for 'Password@123')
--       In production, change all credentials immediately.
-- ============================================================================

USE mahila_shg_portal;

-- 1. Roles
INSERT INTO roles (id, name, description) VALUES
(1, 'ADMIN', 'Platform Administrator with full governance access'),
(2, 'SHG', 'Women Self-Help Group (Mahila Bachat Gat) seller account'),
(3, 'CUSTOMER', 'Registered buyer on the portal')
ON DUPLICATE KEY UPDATE description = VALUES(description);

-- 2. Users (Password for all demo accounts below: Password@123)
-- BCrypt hash generated with strength 10
INSERT INTO users (id, full_name, email, phone, password_hash, role_id, active, preferred_language) VALUES
(1, 'Portal Administrator', 'admin@mahilaportal.in', '9800000001', '$2a$10$1nqfL5pyt7n09IzjwXD7cu.F.DeRo9A23gGuXA2sWiQendt2auu.i', 1, TRUE, 'en'),
(2, 'Sunita Deshmukh', 'savitribai.shg@mahilaportal.in', '9822001122', '$2a$10$1nqfL5pyt7n09IzjwXD7cu.F.DeRo9A23gGuXA2sWiQendt2auu.i', 2, TRUE, 'mr'),
(3, 'Kavita Patil', 'annapurna.shg@mahilaportal.in', '9822003344', '$2a$10$1nqfL5pyt7n09IzjwXD7cu.F.DeRo9A23gGuXA2sWiQendt2auu.i', 2, TRUE, 'mr'),
(4, 'Meera Jadhav', 'jijau.shg@mahilaportal.in', '9822005566', '$2a$10$1nqfL5pyt7n09IzjwXD7cu.F.DeRo9A23gGuXA2sWiQendt2auu.i', 2, TRUE, 'en'),
(5, 'Priya Kulkarni', 'priya.customer@mahilaportal.in', '9823007788', '$2a$10$1nqfL5pyt7n09IzjwXD7cu.F.DeRo9A23gGuXA2sWiQendt2auu.i', 3, TRUE, 'en'),
(6, 'Rahul Shinde', 'rahul.customer@mahilaportal.in', '9823009900', '$2a$10$1nqfL5pyt7n09IzjwXD7cu.F.DeRo9A23gGuXA2sWiQendt2auu.i', 3, TRUE, 'mr')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

-- 3. SHG Groups
INSERT INTO shg_groups (
    id, user_id, group_name, registration_number, village, taluka, district, state, pincode,
    contact_person, mobile_number, email, description, verification_status, verified_at
) VALUES
(1, 2, 'Savitribai Phule Mahila Bachat Gat', 'MH-SAT-SHG-2021-0142', 'Wai', 'Wai', 'Satara', 'Maharashtra', '412803',
 'Sunita Deshmukh', '9822001122', 'savitribai.shg@mahilaportal.in',
 'Empowering 18 rural women artisans crafting authentic Kolhapuri and Satara handicrafts, bamboo baskets, and handwoven home decor.',
 'VERIFIED', NOW()),
(2, 3, 'Annapurna Grameen Mahila Bachat Gat', 'MH-KOL-SHG-2020-0891', 'Panhala', 'Panhala', 'Kolhapur', 'Maharashtra', '416201',
 'Kavita Patil', '9822003344', 'annapurna.shg@mahilaportal.in',
 'Traditional homemade Maharashtrian masalas, cold-pressed oils, papads, pickles, and organic millet snacks prepared hygienically by 15 women.',
 'VERIFIED', NOW()),
(3, 4, 'Rajmata Jijau Hastakala Bachat Gat', 'MH-PAI-SHG-2024-0318', 'Paithan', 'Paithan', 'Chhatrapati Sambhajinagar', 'Maharashtra', '431107',
 'Meera Jadhav', '9822005566', 'jijau.shg@mahilaportal.in',
 'Handloom Paithani dupattas, embroidered potlis, and traditional Maharashtrian jewellery crafted by women weavers.',
 'PENDING', NULL)
ON DUPLICATE KEY UPDATE group_name = VALUES(group_name);

-- 4. SHG Members
INSERT INTO shg_members (id, shg_group_id, full_name, role_in_group, phone, age, aadhaar_last_four, skill_area, active, joined_date) VALUES
(1, 1, 'Sunita Deshmukh', 'President (अध्यक्षा)', '9822001122', 38, '4521', 'Bamboo & Cane Craft', TRUE, '2021-04-12'),
(2, 1, 'Mangal Pawar', 'Secretary (सचिवा)', '9822001123', 34, '7812', 'Natural Dye Weaving', TRUE, '2021-04-12'),
(3, 1, 'Rekha Chavan', 'Treasurer (कोषाध्यक्षा)', '9822001124', 41, '3390', 'Terracotta & Clay Art', TRUE, '2021-06-01'),
(4, 2, 'Kavita Patil', 'President (अध्यक्षा)', '9822003344', 40, '9120', 'Traditional Masala Blending', TRUE, '2020-08-15'),
(5, 2, 'Sangeeta More', 'Secretary (सचिवा)', '9822003345', 36, '6641', 'Papad & Kurdai Processing', TRUE, '2020-08-15'),
(6, 3, 'Meera Jadhav', 'President (अध्यक्षा)', '9822005566', 35, '5182', 'Paithani Handloom Weaving', TRUE, '2024-01-10')
ON DUPLICATE KEY UPDATE full_name = VALUES(full_name);

-- 5. Categories
INSERT INTO categories (id, name_en, name_mr, slug, description, icon_name, active) VALUES
(1, 'Handicrafts', 'हस्तकला वस्तू', 'handicrafts', 'Traditional rural handicrafts, bamboo baskets, terracotta, and artisan creations', 'bi-palette', TRUE),
(2, 'Homemade Food', 'घरगुती खाद्यपदार्थ', 'homemade-food', 'Authentic Maharashtrian pickles, papads, masalas, laddu, and snacks', 'bi-basket', TRUE),
(3, 'Clothing', 'पारंपरिक वस्त्रे', 'clothing', 'Handloom sarees, cotton kurtas, dupattas, and stitched apparel', 'bi-bag-heart', TRUE),
(4, 'Jewellery', 'दागिने व अलंकार', 'jewellery', 'Handmade oxidized, thread, and traditional Maharashtrian jewellery', 'bi-gem', TRUE),
(5, 'Decorative Items', 'सजावटीच्या वस्तू', 'decorative-items', 'Torans, diyas, wall hangings, and festive handcrafted decor', 'bi-stars', TRUE),
(6, 'Organic Products', 'सेंद्रिय उत्पादने', 'organic-products', 'Chemical-free honey, herbal soaps, cold-pressed oils, and millets', 'bi-flower1', TRUE),
(7, 'Agricultural Products', 'कृषी उत्पादने', 'agricultural-products', 'Farm-fresh grains, pulses, spices, and value-added agro goods', 'bi-tree', TRUE),
(8, 'Handmade Gifts', 'हस्तनिर्मित भेटवस्तू', 'handmade-gifts', 'Curated eco-friendly gift hampers and artisanal souvenir boxes', 'bi-gift', TRUE),
(9, 'Other Products', 'इतर उत्पादने', 'other-products', 'Other quality handmade products by Mahila Bachat Gat', 'bi-grid', TRUE)
ON DUPLICATE KEY UPDATE name_mr = VALUES(name_mr);

-- 6. Products
INSERT INTO products (
    id, shg_group_id, category_id, name, name_mr, description, price, discount_price,
    stock_quantity, unit, approval_status, active, featured, average_rating, review_count
) VALUES
(1, 1, 1, 'Handwoven Bamboo Storage Basket Set', 'हातविणलेली बांबूची टोपली सेट',
 'Eco-friendly, durable 3-piece bamboo storage basket set handwoven by women artisans of Wai, Satara using sustainably harvested bamboo.',
 650.00, 549.00, 25, 'Set of 3', 'APPROVED', TRUE, TRUE, 4.80, 1),
(2, 1, 5, 'Festive Marigold & Cotton Toran', 'झेंडू आणि सुती तोरण',
 'Traditional Maharashtrian doorway toran crafted with hand-braided cotton yarn, wooden beads, and vibrant saffron-green tassels.',
 420.00, 360.00, 40, 'Piece', 'APPROVED', TRUE, TRUE, 5.00, 1),
(3, 2, 2, 'Kolhapuri Kanda Lasun Masala (500g)', 'कोल्हापुरी कांदा लसूण मसाला (५०० ग्रॅम)',
 'Authentic sun-dried Kolhapuri Kanda Lasun Masala pounded in small batches without preservatives or artificial colours.',
 320.00, 285.00, 60, '500g Pack', 'APPROVED', TRUE, TRUE, 4.90, 1),
(4, 2, 2, 'Homemade Nachni (Ragi) Papad (500g)', 'घरगुती नाचणी पापड (५०० ग्रॅम)',
 'Crispy, iron-rich finger millet papads sun-dried in Panhala by Annapurna Mahila Bachat Gat.',
 210.00, NULL, 45, '500g Pack', 'APPROVED', TRUE, FALSE, 0.00, 0),
(5, 2, 6, 'Wild Forest Raw Honey (500ml)', 'सेंद्रिय रानमधाची बाटली (५०० मिली)',
 'Pure unprocessed multifloral honey ethically harvested from Sahyadri foothills.',
 480.00, 440.00, 30, '500ml Bottle', 'APPROVED', TRUE, TRUE, 0.00, 0),
(6, 1, 8, 'Rural Artisan Eco Gift Hamper', 'ग्रामीण हस्तकला इको भेटवस्तू संच',
 'Curated gift box containing a terracotta diya pair, hand-painted bookmark, and woven jute pouch.',
 799.00, 699.00, 18, 'Gift Box', 'APPROVED', TRUE, FALSE, 0.00, 0),
(7, 1, 4, 'Handcrafted Silk Thread Jhumka Earrings', 'रेशमी धाग्याचे झुमके',
 'Lightweight festive jhumka earrings wrapped with vibrant green and saffron silk threads.',
 250.00, 199.00, 50, 'Pair', 'APPROVED', TRUE, FALSE, 0.00, 0),
(8, 2, 7, 'Organic Indrayani Rice (2 kg)', 'सेंद्रिय इंद्रायणी तांदूळ (२ किलो)',
 'Aromatic Indrayani rice grown sustainably by women farmers in the Sahyadri belt.',
 280.00, 260.00, 80, '2 kg Bag', 'APPROVED', TRUE, FALSE, 0.00, 0)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 7. Product Images (SVG/data-free clean URLs or local assets served by backend/frontend)
INSERT INTO product_images (id, product_id, image_url, is_primary, sort_order) VALUES
(1, 1, '/images/products/bamboo-basket.svg', TRUE, 1),
(2, 2, '/images/products/festive-toran.svg', TRUE, 1),
(3, 3, '/images/products/kolhapuri-masala.svg', TRUE, 1),
(4, 4, '/images/products/nachni-papad.svg', TRUE, 1),
(5, 5, '/images/products/forest-honey.svg', TRUE, 1),
(6, 6, '/images/products/eco-gift-hamper.svg', TRUE, 1),
(7, 7, '/images/products/silk-jhumka.svg', TRUE, 1),
(8, 8, '/images/products/indrayani-rice.svg', TRUE, 1)
ON DUPLICATE KEY UPDATE image_url = VALUES(image_url);

-- 8. Addresses
INSERT INTO addresses (id, user_id, recipient_name, phone, address_line1, village_or_city, taluka, district, state, pincode, landmark, is_default) VALUES
(1, 5, 'Priya Kulkarni', '9823007788', 'Flat 402, Sahyadri Residency, Kothrud', 'Pune', 'Haveli', 'Pune', 'Maharashtra', '411038', 'Near Karve Statue', TRUE),
(2, 6, 'Rahul Shinde', '9823009900', '18, Shivaji Nagar, Near Bus Stand', 'Satara', 'Satara', 'Satara', 'Maharashtra', '415001', 'Opposite ZP Office', TRUE)
ON DUPLICATE KEY UPDATE recipient_name = VALUES(recipient_name);

-- 9. Sample Orders & Order Items & Payments
INSERT INTO orders (id, order_number, customer_id, address_id, shipping_recipient_name, shipping_phone, shipping_full_address, subtotal_amount, delivery_charge, total_amount, status, payment_method, placed_at) VALUES
(1, 'MSSP-2026-10001', 5, 1, 'Priya Kulkarni', '9823007788', 'Flat 402, Sahyadri Residency, Kothrud, Pune, Pune, Maharashtra - 411038', 834.00, 0.00, 834.00, 'DELIVERED', 'COD', DATE_SUB(NOW(), INTERVAL 5 DAY)),
(2, 'MSSP-2026-10002', 6, 2, 'Rahul Shinde', '9823009900', '18, Shivaji Nagar, Near Bus Stand, Satara, Satara, Maharashtra - 415001', 360.00, 50.00, 410.00, 'CONFIRMED', 'COD', DATE_SUB(NOW(), INTERVAL 1 DAY))
ON DUPLICATE KEY UPDATE status = VALUES(status);

INSERT INTO order_items (id, order_id, product_id, shg_group_id, product_name, quantity, unit_price, line_total, item_status) VALUES
(1, 1, 1, 1, 'Handwoven Bamboo Storage Basket Set', 1, 549.00, 549.00, 'DELIVERED'),
(2, 1, 3, 2, 'Kolhapuri Kanda Lasun Masala (500g)', 1, 285.00, 285.00, 'DELIVERED'),
(3, 2, 2, 1, 'Festive Marigold & Cotton Toran', 1, 360.00, 360.00, 'CONFIRMED')
ON DUPLICATE KEY UPDATE item_status = VALUES(item_status);

INSERT INTO payments (id, order_id, payment_method, provider, transaction_reference, amount, payment_status, payment_date) VALUES
(1, 1, 'COD', 'COD', 'COD-MSSP-2026-10001', 834.00, 'PAID', DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 2, 'COD', 'COD', 'COD-MSSP-2026-10002', 410.00, 'PENDING', NULL)
ON DUPLICATE KEY UPDATE payment_status = VALUES(payment_status);

-- 10. Sample Reviews
INSERT INTO reviews (id, product_id, user_id, rating, title, comment, verified_purchase) VALUES
(1, 1, 5, 5, 'Beautiful craftsmanship!', 'Sturdy bamboo baskets and very neat finishing by Savitribai SHG.', TRUE),
(2, 3, 5, 5, 'Authentic Kolhapuri taste', 'Fresh aroma and rich spices, feels truly homemade.', TRUE),
(3, 2, 6, 5, 'Vibrant festive toran', 'Bright saffron and green colors look wonderful on our main door.', FALSE)
ON DUPLICATE KEY UPDATE comment = VALUES(comment);

-- 11. Sample Notifications
INSERT INTO notifications (id, user_id, title, message, type, is_read, reference_id) VALUES
(1, 2, 'New Order Received', 'Order #MSSP-2026-10002 includes Festive Marigold & Cotton Toran.', 'ORDER', FALSE, 2),
(2, 5, 'Order Delivered', 'Your order #MSSP-2026-10001 has been delivered. Thank you for supporting rural women!', 'ORDER', TRUE, 1),
(3, 1, 'SHG Verification Pending', 'Rajmata Jijau Hastakala Bachat Gat is awaiting admin verification.', 'SHG_APPROVAL', FALSE, 3)
ON DUPLICATE KEY UPDATE title = VALUES(title);
