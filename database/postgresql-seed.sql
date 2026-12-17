-- ===================================================================
-- E-Bookstore Capstone PostgreSQL DML Seed Data
-- ===================================================================

-- Users
INSERT INTO users (id, email, password_hash, full_name, phone, role, created_at) VALUES
(1, 'john.doe@example.com', '$2a$10$/Aok2OzIe.oxNd2Yca3ZcuFCQvMoLZJMI.ty0vsl2tq5AX5J3mHH.', 'John Doe', '+1-415-555-0143', 'CUSTOMER', NOW()),
(2, 'sarah.connor@example.com', '$2a$10$/Aok2OzIe.oxNd2Yca3ZcuFCQvMoLZJMI.ty0vsl2tq5AX5J3mHH.', 'Sarah Connor', '+1-212-555-0199', 'CUSTOMER', NOW()),
(3, 'admin@ebookstore.com', '$2a$10$/Aok2OzIe.oxNd2Yca3ZcuFCQvMoLZJMI.ty0vsl2tq5AX5J3mHH.', 'Store Administrator', '+1-800-555-0100', 'ADMIN', NOW())
ON CONFLICT (id) DO NOTHING;

-- Categories
INSERT INTO categories (id, name, slug, description, icon_class) VALUES
(1, 'Artificial Intelligence & Data Science', 'ai-data-science', 'Machine learning, deep learning, LLMs and analytics', 'fa-brain'),
(2, 'Cloud Computing & DevOps', 'cloud-devops', 'AWS, Azure, GCP, Kubernetes, Docker, and CI/CD', 'fa-cloud'),
(3, 'FullStack Software Engineering', 'software-engineering', 'React, TypeScript, Spring Boot, Node.js, and Java', 'fa-code'),
(4, 'Cybersecurity & Privacy', 'cybersecurity', 'Network security, ethical hacking, and cryptography', 'fa-shield-halved'),
(5, 'Business & Leadership', 'business-leadership', 'Tech management, Agile, Lean startups, and transformation', 'fa-briefcase')
ON CONFLICT (id) DO NOTHING;

-- Brands
INSERT INTO brands (id, name, code, country, website) VALUES
(1, 'O''Reilly Media', 'OREILLY', 'United States', 'https://www.oreilly.com'),
(2, 'Manning Publications', 'MANNING', 'United States', 'https://www.manning.com'),
(3, 'Packt Publishing', 'PACKT', 'United Kingdom', 'https://www.packtpub.com'),
(4, 'Addison-Wesley Professional', 'ADDISON', 'United States', 'https://www.informit.com'),
(5, 'No Starch Press', 'NOSTARCH', 'United States', 'https://nostarch.com'),
(6, 'Wiley & Sons', 'WILEY', 'United States', 'https://www.wiley.com')
ON CONFLICT (id) DO NOTHING;

-- Books
INSERT INTO books (id, title, author, isbn, description, price, rating, reviews_count, stock_quantity, cover_image_url, publication_year, delivery_estimate_days, category_id, brand_id) VALUES
(1, 'Designing Machine Learning Systems', 'Chip Huyen', '978-1098107963', 'A comprehensive holistic approach to planning, building, deploying, testing, and maintaining production-ready machine learning applications.', 44.99, 4.85, 342, 35, 'https://images.unsplash.com/photo-1544716278-ca5e3f4abd8c?w=400&q=80', 2022, '2-3 Business Days', 1, 1),
(2, 'Generative AI on AWS & Cloud', 'Chris Fregly & Antje Barth', '978-1098159221', 'Building and scaling generative AI applications using Large Language Models, Foundation Models, and Agentic workflows on enterprise cloud.', 49.99, 4.78, 189, 42, 'https://images.unsplash.com/photo-1512820790803-83ca734da794?w=400&q=80', 2024, '1-2 Business Days', 1, 1),
(3, 'Deep Learning with Python (2nd Edition)', 'François Chollet', '978-1617296864', 'Introduces the field of deep learning using the Python language and the powerful Keras library by the creator of Keras himself.', 54.99, 4.90, 520, 28, 'https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=400&q=80', 2021, '2-3 Business Days', 1, 2),
(4, 'Cloud Native Spring in Action', 'Thomas Vitale', '978-1617298813', 'Build production-ready, resilient microservices with Spring Boot, Spring Cloud, Docker, Testcontainers, and Kubernetes.', 47.95, 4.82, 145, 30, 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=400&q=80', 2023, '1-2 Business Days', 2, 2),
(5, 'Kubernetes: Up and Running (3rd Edition)', 'Brendan Burns & Kelsey Hightower', '978-1098120290', 'Dive into Kubernetes to learn how to containerize applications, manage microservices at scale, and orchestrate hybrid cloud infrastructure.', 42.50, 4.75, 410, 50, 'https://images.unsplash.com/photo-1607799279861-4dd421887fb3?w=400&q=80', 2022, '2-4 Business Days', 2, 1),
(6, 'Clean Architecture: A Craftsman''s Guide', 'Robert C. Martin', '978-0134494164', 'Practical software architecture solutions for universal rules of design, separation of concerns, and robust testable system modules.', 38.99, 4.88, 890, 60, 'https://images.unsplash.com/photo-1532012164546-f432f2e3edd1?w=400&q=80', 2018, '2-3 Business Days', 3, 4),
(7, 'Designing Data-Intensive Applications', 'Martin Kleppmann', '978-1449373320', 'The big ideas behind reliable, scalable, and maintainable systems covering storage engines, distributed transactions, stream processing, and consensus.', 48.00, 4.95, 1250, 45, 'https://images.unsplash.com/photo-1589829085413-56de8ae18c73?w=400&q=80', 2017, '1-2 Business Days', 3, 1),
(8, 'FullStack React with TypeScript & Spring Boot', 'Anthony Accomazzo', '978-1987595291', 'Master modern web development with TypeScript, React Hooks, Redux Toolkit, and RESTful Spring Boot microservices.', 39.99, 4.65, 98, 25, 'https://images.unsplash.com/photo-1633356122544-f134324a6cee?w=400&q=80', 2023, '2-3 Business Days', 3, 3),
(9, 'Practical Malware Analysis & Reverse Engineering', 'Michael Sikorski', '978-1593272906', 'Hands-on guide to dissecting malicious software, debugging assembly, kernel analysis, and incident response.', 46.50, 4.80, 280, 20, 'https://images.unsplash.com/photo-1563986768609-322da13575f3?w=400&q=80', 2012, '3-5 Business Days', 4, 5),
(10, 'The Phoenix Project: IT, DevOps & Agile', 'Gene Kim, Kevin Behr, George Spafford', '978-1942788294', 'A classic novel about IT, DevOps, and helping your business win in the fast-paced modern economy.', 22.95, 4.89, 2100, 80, 'https://images.unsplash.com/photo-1454165804606-c3d57bc86b40?w=400&q=80', 2018, '1-2 Business Days', 5, 6)
ON CONFLICT (id) DO NOTHING;

-- Addresses
INSERT INTO addresses (id, user_id, recipient_name, street_address, city, state, postal_code, country, phone, is_default) VALUES
(1, 1, 'John Doe', '123 Silicon Boulevard, Suite 400', 'San Francisco', 'CA', '94107', 'United States', '+1-415-555-0143', TRUE),
(2, 1, 'John Doe (Office)', '500 Tech Park Way, Floor 12', 'Palo Alto', 'CA', '94301', 'United States', '+1-415-555-0143', FALSE)
ON CONFLICT (id) DO NOTHING;

-- Gift Points
INSERT INTO gift_points (id, user_id, balance, last_updated) VALUES
(1, 1, 250, NOW()),
(2, 2, 150, NOW()),
(3, 3, 500, NOW())
ON CONFLICT (id) DO NOTHING;

-- Reset Sequences
SELECT setval('users_id_seq', (SELECT MAX(id) FROM users));
SELECT setval('categories_id_seq', (SELECT MAX(id) FROM categories));
SELECT setval('brands_id_seq', (SELECT MAX(id) FROM brands));
SELECT setval('books_id_seq', (SELECT MAX(id) FROM books));
SELECT setval('addresses_id_seq', (SELECT MAX(id) FROM addresses));
SELECT setval('gift_points_id_seq', (SELECT MAX(id) FROM gift_points));
