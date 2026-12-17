package com.hcl.books.dto;

public record UpdateBookRequest(
        String isbn,
        String title,
        String author,
        String genre,
        int publishedYear,
        double price
) {
}
