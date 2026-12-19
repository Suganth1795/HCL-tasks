package com.hcl.books.service;

import com.hcl.books.dto.AuthorResponse;
import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.CreateBookRequest;
import com.hcl.books.dto.PatchBookRequest;
import com.hcl.books.dto.UpdateBookRequest;
import com.hcl.books.mapper.BookMapper;
import com.hcl.books.model.Author;
import com.hcl.books.model.Book;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final Map<Long, Author> authors = new ConcurrentHashMap<>();
    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong bookIdSequence = new AtomicLong(0);
    private final BookMapper mapper;

    public BookService(BookMapper mapper) {
        this.mapper = mapper;
        seedData();
    }

    private void seedData() {
        authors.put(1L, new Author(1L, "Joshua Bloch", "USA"));
        authors.put(2L, new Author(2L, "Martin Kleppmann", "UK"));
        authors.put(3L, new Author(3L, "Craig Walls", "USA"));

        create(new CreateBookRequest("978-0134685991", "Effective Java", 1L, "Programming", 2018, 48.00));
        create(new CreateBookRequest("978-0321336781", "Java Concurrency in Practice (Contributor)", 1L, "Concurrency", 2006, 54.00));
        create(new CreateBookRequest("978-1449373320", "Designing Data-Intensive Applications", 2L, "Distributed Systems", 2017, 52.00));
        create(new CreateBookRequest("978-1617294945", "Spring in Action", 3L, "Spring", 2022, 45.00));
    }

    public List<BookResponse> search(String title, String author, String genre) {
        return books.values().stream()
                .filter(b -> title == null || title.isBlank()
                        || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || author.isBlank()
                        || b.getAuthorName().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> genre == null || genre.isBlank()
                        || b.getGenre().equalsIgnoreCase(genre))
                .sorted(Comparator.comparingLong(Book::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public Optional<BookResponse> findById(Long id) {
        return Optional.ofNullable(books.get(id)).map(mapper::toResponse);
    }

    public BookResponse create(CreateBookRequest request) {
        Author author = authors.get(request.authorId());
        String authorName = author != null ? author.getName() : "Unknown Author";
        long id = bookIdSequence.incrementAndGet();
        Book book = new Book(
                id,
                request.isbn(),
                request.title(),
                request.authorId(),
                authorName,
                request.genre(),
                request.publishedYear(),
                request.price()
        );
        books.put(id, book);
        return mapper.toResponse(book);
    }

    public Optional<BookResponse> update(Long id, UpdateBookRequest request) {
        Book existing = books.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        Author author = authors.get(request.authorId());
        existing.setIsbn(request.isbn());
        existing.setTitle(request.title());
        existing.setAuthorId(request.authorId());
        existing.setAuthorName(author != null ? author.getName() : "Unknown Author");
        existing.setGenre(request.genre());
        existing.setPublishedYear(request.publishedYear());
        existing.setPrice(request.price());
        return Optional.of(mapper.toResponse(existing));
    }

    /**
     * Partial update: only modifies fields that are non-null in PatchBookRequest.
     */
    public Optional<BookResponse> patch(Long id, PatchBookRequest request) {
        Book existing = books.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        if (request.isbn() != null) {
            existing.setIsbn(request.isbn());
        }
        if (request.title() != null) {
            existing.setTitle(request.title());
        }
        if (request.genre() != null) {
            existing.setGenre(request.genre());
        }
        if (request.publishedYear() != null) {
            existing.setPublishedYear(request.publishedYear());
        }
        if (request.price() != null) {
            existing.setPrice(request.price());
        }
        return Optional.of(mapper.toResponse(existing));
    }

    public boolean deleteById(Long id) {
        return books.remove(id) != null;
    }

    public List<AuthorResponse> findAllAuthors() {
        return authors.values().stream()
                .sorted(Comparator.comparingLong(Author::getId))
                .map(mapper::toAuthorResponse)
                .toList();
    }

    public Optional<List<BookResponse>> findBooksByAuthorId(Long authorId) {
        if (!authors.containsKey(authorId)) {
            return Optional.empty();
        }
        List<BookResponse> authorBooks = books.values().stream()
                .filter(b -> authorId.equals(b.getAuthorId()))
                .sorted(Comparator.comparingLong(Book::getId))
                .map(mapper::toResponse)
                .toList();
        return Optional.of(authorBooks);
    }
}
