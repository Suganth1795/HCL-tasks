CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    isbn VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(150) NOT NULL,
    author VARCHAR(100) NOT NULL,
    genre VARCHAR(60) NOT NULL,
    published_year INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL
);

CREATE INDEX idx_books_author ON books (author);
