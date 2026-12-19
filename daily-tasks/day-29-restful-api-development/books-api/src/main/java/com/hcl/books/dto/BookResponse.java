package com.hcl.books.dto;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        Long authorId,
        String authorName,
        String genre,
        int publishedYear,
        double price
) {
}
