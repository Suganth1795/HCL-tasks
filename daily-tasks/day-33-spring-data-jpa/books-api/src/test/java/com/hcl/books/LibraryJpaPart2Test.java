package com.hcl.books;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.hcl.books.entity.Author;
import com.hcl.books.entity.Book;
import com.hcl.books.repository.AuthorRepository;
import com.hcl.books.repository.BookRepository;
import com.hcl.books.service.BorrowService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

@SpringBootTest
class LibraryJpaPart2Test {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BorrowService borrowService;

    private Long savedBookId;

    @BeforeEach
    void setup() {
        authorRepository.deleteAll();
        Author bloch = new Author("Joshua Bloch");
        bloch.addBook(new Book("Effective Java", 5));
        bloch.addBook(new Book("Java Puzzlers", 3));
        authorRepository.save(bloch);

        savedBookId = bookRepository.findAll().get(0).getId();
    }

    @Test
    void fetchJoinLoadsAuthorsAndBooksWithoutNPlusOne() {
        List<Author> authors = authorRepository.findAllWithBooks();
        assertEquals(1, authors.size());
        assertEquals(2, authors.get(0).getBooks().size());
    }

    @Test
    void paginationAndSortingReturnsExpectedPage() {
        Page<Book> page = borrowService.listBooksPaged(0, 1, "title");
        assertEquals(2, page.getTotalElements());
        assertEquals(2, page.getTotalPages());
        assertEquals("Effective Java", page.getContent().get(0).getTitle());
    }

    @Test
    void transactionalBorrowRollsBackOnFailure() {
        assertThrows(RuntimeException.class, () -> borrowService.borrowBook(savedBookId, true));
        Book afterRollback = bookRepository.findById(savedBookId).orElseThrow();
        assertEquals(5, afterRollback.getAvailableCopies());
    }

    @Test
    void optimisticLockingVersionConflictThrowsException() {
        Book tx1Copy = bookRepository.findById(savedBookId).orElseThrow();
        Book tx2Copy = bookRepository.findById(savedBookId).orElseThrow();

        tx1Copy.setAvailableCopies(tx1Copy.getAvailableCopies() - 1);
        bookRepository.saveAndFlush(tx1Copy); // increments @Version from 0 to 1

        tx2Copy.setAvailableCopies(tx2Copy.getAvailableCopies() - 1); // stale version 0
        assertThrows(ObjectOptimisticLockingFailureException.class, () -> bookRepository.saveAndFlush(tx2Copy));
    }
}
