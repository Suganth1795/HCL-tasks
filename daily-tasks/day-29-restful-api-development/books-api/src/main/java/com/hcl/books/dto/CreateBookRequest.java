package com.hcl.books.dto;

public record CreateBookRequest(
        String isbn,
        String title,
        Long authorId,
        String genre,
        int publishedYear,
        double price
) {
}
