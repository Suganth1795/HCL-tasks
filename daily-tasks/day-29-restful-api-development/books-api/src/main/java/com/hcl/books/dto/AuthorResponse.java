package com.hcl.books.dto;

public record AuthorResponse(
        Long id,
        String name,
        String country
) {
}
