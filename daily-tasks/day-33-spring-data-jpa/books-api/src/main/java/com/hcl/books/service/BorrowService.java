package com.hcl.books.service;

import com.hcl.books.entity.Book;
import com.hcl.books.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BorrowService {

    private final BookRepository bookRepository;

    public BorrowService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public Page<Book> listBooksPaged(int page, int size, String sortBy) {
        return bookRepository.findAll(PageRequest.of(page, size, Sort.by(sortBy).ascending()));
    }

    /**
     * Transactional borrow operation: decrements availableCopies.
     * If simulatePostDebitFailure is true, throws RuntimeException so Spring rolls back the decrement.
     */
    @Transactional
    public Book borrowBook(Long bookId, boolean simulatePostDebitFailure) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new IllegalArgumentException("Book not found: " + bookId));
        if (book.getAvailableCopies() <= 0) {
            throw new IllegalStateException("No available copies for: " + book.getTitle());
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(book);

        if (simulatePostDebitFailure) {
            throw new RuntimeException("Simulated downstream audit failure -> triggering @Transactional rollback");
        }
        return book;
    }
}
