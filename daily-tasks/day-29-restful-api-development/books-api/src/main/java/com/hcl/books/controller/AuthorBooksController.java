package com.hcl.books.controller;

import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.service.BookService;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Nested resource controller exposing /api/v1/authors/{id}/books
 * with JSON and XML content negotiation.
 */
@RestController
@RequestMapping(
        value = "/api/v1/authors",
        produces = { MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE }
)
public class AuthorBooksController {

    private final BookService bookService;

    public AuthorBooksController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public ResponseEntity<List<AuthorResponse>> getAuthors() {
        return ResponseEntity.ok(bookService.findAllAuthors());
    }

    @GetMapping("/{id}/books")
    public ResponseEntity<List<BookResponse>> getBooksByAuthor(@PathVariable Long id) {
        return bookService.findBooksByAuthorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
