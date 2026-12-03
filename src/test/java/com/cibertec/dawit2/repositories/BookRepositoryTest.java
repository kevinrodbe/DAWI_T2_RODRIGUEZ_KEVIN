package com.cibertec.dawit2.repositories;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cibertec.dawit2.entity.BookEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryTest {

    private static final String ISBN = "9990000000017";

    private final IBookRepository bookRepository;

    private BookEntity saved;

    BookRepositoryTest(IBookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @BeforeEach
    void setUp() {
        saved = bookRepository.saveAndFlush(BookEntity.builder()
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn(ISBN)
                .stock(10)
                .build());
    }

    @Test
    void existsByIsbn_whenRegistered_returnsTrue() {
        assertTrue(bookRepository.existsByIsbn(ISBN));
    }

    @Test
    void existsByIsbn_whenNotRegistered_returnsFalse() {
        assertFalse(bookRepository.existsByIsbn("0000000000000"));
    }

    @Test
    void existsByIsbnAndOtherId_forSameBook_returnsFalse() {
        assertFalse(bookRepository.existsByIsbnAndOtherId(ISBN, saved.getId()));
    }

    @Test
    void existsByIsbnAndOtherId_forAnotherBook_returnsTrue() {
        assertTrue(bookRepository.existsByIsbnAndOtherId(ISBN, saved.getId() + 1));
    }
}
