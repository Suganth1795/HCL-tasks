package com.hcl.books.dto;

public record BookResponse(
        Long id,
        String isbn,
        String title,
        String author,
        String genre,
        int publishedYear,
        double price
) {
}
