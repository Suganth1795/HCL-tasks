package com.hcl.books.service;

import com.hcl.books.dto.BookResponse;
import com.hcl.books.dto.CreateBookRequest;
import com.hcl.books.dto.UpdateBookRequest;
import com.hcl.books.mapper.BookMapper;
import com.hcl.books.model.Book;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

/**
 * In-memory Book catalog service backed by ConcurrentHashMap.
 */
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
        create(new CreateBookRequest("978-1617294945", "Spring in Action", "Craig Walls", "Spring", 2022, 45.00));
        create(new CreateBookRequest("978-0132350884", "Clean Code", "Robert C. Martin", "Software Engineering", 2008, 40.00));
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

    public Optional<BookResponse> findById(Long id) {
        return Optional.ofNullable(store.get(id)).map(mapper::toResponse);
    }

    public BookResponse create(CreateBookRequest request) {
        long id = idSequence.incrementAndGet();
        Book book = mapper.toEntity(id, request);
        store.put(id, book);
        return mapper.toResponse(book);
    }

    public Optional<BookResponse> update(Long id, UpdateBookRequest request) {
        Book existing = store.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        mapper.updateEntity(existing, request);
        return Optional.of(mapper.toResponse(existing));
    }

    public boolean deleteById(Long id) {
        return store.remove(id) != null;
    }
}
