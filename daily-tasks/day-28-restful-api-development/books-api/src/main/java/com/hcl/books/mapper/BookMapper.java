package com.hcl.books.mapper;

import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.CreateBookRequest;
import com.hcl.books.dto.UpdateBookRequest;
import com.hcl.books.model.Book;
import org.springframework.stereotype.Component;

/**
 * Maps between Book entities and immutable DTO records.
 */
@Component
public class BookMapper {

    public Book toEntity(Long id, CreateBookRequest request) {
        return new Book(
                id,
                request.isbn(),
                request.title(),
                request.author(),
                request.genre(),
                request.publishedYear(),
                request.price()
        );
    }

    public void updateEntity(Book book, UpdateBookRequest request) {
        book.setIsbn(request.isbn());
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setGenre(request.genre());
        book.setPublishedYear(request.publishedYear());
        book.setPrice(request.price());
    }

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getPublishedYear(),
                book.getPrice()
        );
    }
}
