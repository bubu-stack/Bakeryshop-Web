CREATE DATABASE IF NOT EXISTS bakeryshop
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE bakeryshop;

DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS products;

CREATE TABLE products (
  id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(80) NOT NULL,
  category VARCHAR(20) NOT NULL,
  flavor VARCHAR(30) NOT NULL,
  price DECIMAL(6,2) NOT NULL,
  qty INT NOT NULL DEFAULT 0,
  CONSTRAINT chk_products_price CHECK (price >= 0),
  CONSTRAINT chk_products_qty CHECK (qty >= 0)
);

CREATE TABLE customers (
  customer_id INT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(60) NOT NULL,
  email VARCHAR(254) NOT NULL,
  phone VARCHAR(30) NOT NULL,
  CONSTRAINT uq_customers_email UNIQUE (email)
);

CREATE TABLE orders (
  order_id INT PRIMARY KEY AUTO_INCREMENT,
  customer_id INT NOT NULL,
  order_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_customer
    FOREIGN KEY (customer_id)
    REFERENCES customers(customer_id)
);

CREATE TABLE order_items (
  order_id INT NOT NULL,
  product_id INT NOT NULL,
  qty INT NOT NULL,
  unit_price DECIMAL(6,2) NOT NULL,
  PRIMARY KEY (order_id, product_id),
  CONSTRAINT chk_order_items_qty CHECK (qty > 0),
  CONSTRAINT chk_order_items_price CHECK (unit_price >= 0),
  CONSTRAINT fk_order_items_order
    FOREIGN KEY (order_id)
    REFERENCES orders(order_id)
    ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product
    FOREIGN KEY (product_id)
    REFERENCES products(id)
);

INSERT INTO products (name, category, flavor, price, qty) VALUES
  ('Fudgy Brownie', 'brownie', 'classic', 4.50, 50),
  ('Walnut Brownie', 'brownie', 'walnut', 5.00, 40),
  ('Choco Chip Cookie', 'cookie', 'chocolate chip', 2.20, 80),
  ('Matcha Cookie', 'cookie', 'matcha', 2.60, 60),
  ('Vanilla Cupcake', 'cupcake', 'vanilla', 3.80, 30),
  ('Red Velvet Cupcake', 'cupcake', 'red velvet', 4.20, 25);
