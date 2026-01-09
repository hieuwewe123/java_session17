CREATE DATABASE shop_db;

CREATE TABLE product (
                         id SERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         price DECIMAL(10,2) NOT NULL,
                         UNIQUE(name)
);

CREATE TABLE customer (
                          id SERIAL PRIMARY KEY,
                          name VARCHAR(255) NOT NULL,
                          email VARCHAR(255) UNIQUE
);

CREATE TABLE "order" (
                         id SERIAL PRIMARY KEY,
                         customer_id INT NOT NULL REFERENCES customer(id) ON DELETE CASCADE,
                         order_date DATE NOT NULL,
                         total_amount DECIMAL(10,2) NOT NULL
);
