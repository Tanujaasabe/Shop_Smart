-- Reference MySQL schema. Spring Boot creates these tables automatically
-- (ddl-auto=update), so running this file is optional.
CREATE DATABASE IF NOT EXISTS shopdb;
USE shopdb;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  phone VARCHAR(255),
  password_hash VARCHAR(255),
  role VARCHAR(255),
  blocked BIT NOT NULL DEFAULT 0,
  token VARCHAR(255),
  token_expiry DATETIME(6)
);

CREATE TABLE IF NOT EXISTS restaurants (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255),
  type VARCHAR(255),
  address VARCHAR(255),
  active BIT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS products (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255),
  category ENUM('CHOCOLATE_CAKE','CLOTHES','DAIRY','FOOD','FRUITS_VEGETABLES','GIFT','GROCERY','ICECREAM_COLDDRINK'),
  price DECIMAL(38,2),
  image_url VARCHAR(255),
  available BIT NOT NULL DEFAULT 1,
  restaurant_id BIGINT,
  FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
);

CREATE TABLE IF NOT EXISTS ads (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255),
  message VARCHAR(255),
  festival VARCHAR(255),
  image_url VARCHAR(255),
  start_date DATE,
  end_date DATE,
  active BIT NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT,
  total DECIMAL(38,2),
  address VARCHAR(255),
  payment_method VARCHAR(255),
  payment_status VARCHAR(255),
  status VARCHAR(255),
  otp_hash VARCHAR(255),
  otp_expiry DATETIME(6),
  otp_attempts INT NOT NULL DEFAULT 0,
  created_at DATETIME(6),
  FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS order_items (
  order_id BIGINT NOT NULL,
  product_id BIGINT,
  product_name VARCHAR(255),
  price DECIMAL(38,2),
  quantity INT NOT NULL,
  FOREIGN KEY (order_id) REFERENCES orders(id)
);
