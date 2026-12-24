package com.hcl.books.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public class BookDto {

    @Schema(description = "Payload for creating a new book")
    public record CreateBookRequest(
            @Schema(description = "ISBN-13 identifier", example = "978-0134685991")
            @NotBlank String isbn,

            @Schema(description = "Book title", example = "Effective Java")
            @NotBlank String title,

            @Schema(description = "Author full name", example = "Joshua Bloch")
            @NotBlank String author,

            @Schema(description = "Unit price in USD", example = "48.00")
            @Positive double price
    ) {}

    @Schema(description = "Book resource representation")
    public record BookResponse(
            @Schema(description = "Unique book ID", example = "1")
            Long id,

            @Schema(description = "ISBN-13 identifier", example = "978-0134685991")
            String isbn,

            @Schema(description = "Book title", example = "Effective Java")
            String title,

            @Schema(description = "Author full name", example = "Joshua Bloch")
            String author,

            @Schema(description = "Unit price in USD", example = "48.00")
            double price
    ) {}
}
