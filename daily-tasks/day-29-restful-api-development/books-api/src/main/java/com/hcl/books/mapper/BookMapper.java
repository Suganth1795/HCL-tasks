package com.hcl.books.mapper;

import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.model.Author;
import com.hcl.books.model.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthorId(),
                book.getAuthorName(),
                book.getGenre(),
                book.getPublishedYear(),
                book.getPrice()
        );
    }

    public AuthorResponse toAuthorResponse(Author author) {
        return new AuthorResponse(author.getId(), author.getName(), author.getCountry());
    }
}
