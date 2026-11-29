-- CampusMart database schema (run this in phpMyAdmin > SQL tab, or the XAMPP MySQL shell)
CREATE DATABASE IF NOT EXISTS campusmart
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campusmart;

-- Student accounts (a user is either a BUYER or a SELLER)
CREATE TABLE IF NOT EXISTS users (
    user_id       INT AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(100) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    user_role     ENUM('BUYER', 'SELLER') NOT NULL
) ENGINE = InnoDB;

-- Items listed for sale
CREATE TABLE IF NOT EXISTS products (
    product_id  INT AUTO_INCREMENT PRIMARY KEY,
    seller_id   INT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    price       DECIMAL(10,2) NOT NULL,
    category    VARCHAR(30) NOT NULL,
    photo_path  VARCHAR(255),
    status      ENUM('AVAILABLE', 'SOLD') NOT NULL DEFAULT 'AVAILABLE',
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES users(user_id)
) ENGINE = InnoDB;

-- A buyer's completed checkout
CREATE TABLE IF NOT EXISTS orders (
    order_id     INT AUTO_INCREMENT PRIMARY KEY,
    buyer_id     INT NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    order_date   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (buyer_id) REFERENCES users(user_id)
) ENGINE = InnoDB;

-- Items inside an order (price is saved as it was at checkout)
CREATE TABLE IF NOT EXISTS order_items (
    order_id   INT NOT NULL,
    product_id INT NOT NULL,
    price      DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (order_id, product_id),
    FOREIGN KEY (order_id)   REFERENCES orders(order_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
) ENGINE = InnoDB;

-- Buyer ratings of sellers (one review per buyer-seller pair)
CREATE TABLE IF NOT EXISTS reviews (
    review_id    INT AUTO_INCREMENT PRIMARY KEY,
    reviewer_id  INT NOT NULL,
    seller_id    INT NOT NULL,
    rating       TINYINT NOT NULL,
    comment_text VARCHAR(255),
    created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (reviewer_id, seller_id),
    CHECK (rating BETWEEN 1 AND 5),
    FOREIGN KEY (reviewer_id) REFERENCES users(user_id),
    FOREIGN KEY (seller_id)   REFERENCES users(user_id)
) ENGINE = InnoDB;
