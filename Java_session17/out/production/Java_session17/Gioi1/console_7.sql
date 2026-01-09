CREATE DATABASE library_db;



CREATE TABLE books (
                       id SERIAL PRIMARY KEY,
                       title VARCHAR(255) NOT NULL,
                       author VARCHAR(255) NOT NULL,
                       published_year INT NOT NULL,  -- PostgreSQL không có kiểu YEAR, dùng INT
                       price DECIMAL(10,2) NOT NULL,
                       UNIQUE(title, author)         -- Đảm bảo không trùng (title + author)
);