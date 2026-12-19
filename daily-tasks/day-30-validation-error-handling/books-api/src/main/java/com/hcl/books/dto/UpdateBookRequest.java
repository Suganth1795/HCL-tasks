package com.hcl.books.dto;

import com.hcl.books.validation.ValidIsbn;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateBookRequest(
        @NotBlank(message = "ISBN is required")
        @ValidIsbn
        String isbn,

        @NotBlank(message = "Title is required")
        @Size(min = 2, max = 120, message = "Title must be between 2 and 120 characters")
        String title,

        @NotBlank(message = "Author is required")
        @Size(min = 2, max = 80, message = "Author must be between 2 and 80 characters")
        String author,

        @NotBlank(message = "Genre is required")
        String genre,

        @Min(value = 1450, message = "Published year must be 1450 or later")
        @Max(value = 2100, message = "Published year must be 2100 or earlier")
        int publishedYear,

        @Positive(message = "Price must be greater than 0")
        double price
) {
}
