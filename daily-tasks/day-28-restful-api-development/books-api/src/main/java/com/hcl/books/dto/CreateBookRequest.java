package com.hcl.books.dto;

public record CreateBookRequest(
        String isbn,
        String title,
        String author,
        String genre,
        int publishedYear,
        double price
) {
}
