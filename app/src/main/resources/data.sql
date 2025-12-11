--  customers
INSERT INTO customer (id, name, email, created_at) VALUES
 (1, 'Asha Rao', 'asha@yash.com', CURRENT_TIMESTAMP()),
 (2, 'Rahul Mehta', 'rahul@yash.com', CURRENT_TIMESTAMP());
--INSERT INTO customer (name, email, created_at) VALUES ('Asha Rao', 'asha@yash.com', CURRENT_TIMESTAMP());

--  products
INSERT INTO product (id, name, price, active) VALUES
 (1, 'Laptop', 75000.00, TRUE),
 (2, 'Headphones', 3500.00, TRUE),
 (3, 'Mouse', 799.00, TRUE);
