package com.hcl.books.dto;

/**
 * Partial update payload for PATCH /api/v1/books/{id}.
 * Any null field is left unchanged on the existing Book resource.
 */
public record PatchBookRequest(
        String isbn,
        String title,
        String genre,
        Integer publishedYear,
        Double price
) {
}
