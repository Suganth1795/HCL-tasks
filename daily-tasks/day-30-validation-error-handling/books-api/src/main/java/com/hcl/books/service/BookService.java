package com.hcl.books.service;

import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.CreateBookRequest;
import com.hcl.books.dto.PatchBookRequest;
import com.hcl.books.dto.UpdateBookRequest;
import com.hcl.books.exception.BookNotFoundException;
import com.hcl.books.exception.DuplicateIsbnException;
import com.hcl.books.mapper.BookMapper;
import com.hcl.books.model.Book;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class BookService {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(0);
    private final BookMapper mapper;

    public BookService(BookMapper mapper) {
        this.mapper = mapper;
        seedInitialBooks();
    }

    private void seedInitialBooks() {
        create(new CreateBookRequest("978-0134685991", "Effective Java", "Joshua Bloch", "Programming", 2018, 48.00));
        create(new CreateBookRequest("978-1449373320", "Designing Data-Intensive Applications", "Martin Kleppmann", "Distributed Systems", 2017, 52.00));
    }

    public List<BookResponse> search(String title, String author, String genre) {
        return store.values().stream()
                .filter(b -> title == null || title.isBlank()
                        || b.getTitle().toLowerCase().contains(title.toLowerCase()))
                .filter(b -> author == null || author.isBlank()
                        || b.getAuthor().toLowerCase().contains(author.toLowerCase()))
                .filter(b -> genre == null || genre.isBlank()
                        || b.getGenre().equalsIgnoreCase(genre))
                .sorted(Comparator.comparingLong(Book::getId))
                .map(mapper::toResponse)
                .toList();
    }

    public BookResponse findById(Long id) {
        Book book = store.get(id);
        if (book == null) {
            throw new BookNotFoundException(id);
        }
        return mapper.toResponse(book);
    }

    public BookResponse create(CreateBookRequest request) {
        String normalizedIsbn = normalizeIsbn(request.isbn());
        boolean duplicate = store.values().stream()
                .anyMatch(b -> normalizeIsbn(b.getIsbn()).equals(normalizedIsbn));
        if (duplicate) {
            throw new DuplicateIsbnException(request.isbn());
        }
        long id = idSequence.incrementAndGet();
        Book book = mapper.toEntity(id, request);
        store.put(id, book);
        return mapper.toResponse(book);
    }

    public BookResponse update(Long id, UpdateBookRequest request) {
        Book existing = store.get(id);
        if (existing == null) {
            throw new BookNotFoundException(id);
        }
        mapper.updateEntity(existing, request);
        return mapper.toResponse(existing);
    }

    public BookResponse patch(Long id, PatchBookRequest request) {
        Book existing = store.get(id);
        if (existing == null) {
            throw new BookNotFoundException(id);
        }
        if (request.isbn() != null) existing.setIsbn(request.isbn());
        if (request.title() != null) existing.setTitle(request.title());
        if (request.author() != null) existing.setAuthor(request.author());
        if (request.genre() != null) existing.setGenre(request.genre());
        if (request.publishedYear() != null) existing.setPublishedYear(request.publishedYear());
        if (request.price() != null) existing.setPrice(request.price());
        return mapper.toResponse(existing);
    }

    public void deleteById(Long id) {
        if (store.remove(id) == null) {
            throw new BookNotFoundException(id);
        }
    }

    private String normalizeIsbn(String isbn) {
        return isbn.replaceAll("[\\s-]+", "");
    }
}
