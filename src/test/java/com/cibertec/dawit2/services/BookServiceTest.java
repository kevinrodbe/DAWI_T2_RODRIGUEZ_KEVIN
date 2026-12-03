package com.cibertec.dawit2.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cibertec.dawit2.dtos.BookRequestDTO;
import com.cibertec.dawit2.dtos.BookResponseDTO;
import com.cibertec.dawit2.entity.BookEntity;
import com.cibertec.dawit2.exceptions.DuplicateIsbnException;
import com.cibertec.dawit2.exceptions.ResourceNotFoundException;
import com.cibertec.dawit2.repositories.IBookRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    private static final Long BOOK_ID = 1L;
    private static final String ISBN = "9780132350884";

    @Mock
    private IBookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    private BookEntity book;
    private BookRequestDTO request;

    @BeforeEach
    void setUp() {
        book = BookEntity.builder()
                .id(BOOK_ID)
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn(ISBN)
                .stock(10)
                .build();
        request = BookRequestDTO.builder()
                .title("Clean Code 2")
                .author("Robert C. Martin")
                .isbn(ISBN)
                .stock(5)
                .build();
    }

    @Test
    void findAll_returnsMappedBooks() {
        when(bookRepository.findAll()).thenReturn(List.of(book, book));

        List<BookResponseDTO> result = bookService.findAll();

        assertEquals(2, result.size());
        assertEquals("Clean Code", result.getFirst().getTitle());
        assertEquals(ISBN, result.getFirst().getIsbn());
    }

    @Test
    void findById_returnsBook() {
        when(bookRepository.findById(BOOK_ID)).thenReturn(Optional.of(book));

        BookResponseDTO result = bookService.findById(BOOK_ID);

        assertEquals(BOOK_ID, result.getId());
        assertEquals(10, result.getStock());
    }

    @Test
    void findById_whenMissing_throwsNotFound() {
        when(bookRepository.findById(BOOK_ID)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.findById(BOOK_ID));
    }

    @Test
    void create_savesAndReturnsBook() {
        when(bookRepository.existsByIsbn(ISBN)).thenReturn(false);
        when(bookRepository.save(any(BookEntity.class))).thenReturn(book);

        BookResponseDTO result = bookService.create(request);

        assertEquals(BOOK_ID, result.getId());
        verify(bookRepository).save(any(BookEntity.class));
    }

    @Test
    void create_withDuplicateIsbn_throwsConflict() {
        when(bookRepository.existsByIsbn(ISBN)).thenReturn(true);

        assertThrows(DuplicateIsbnException.class, () -> bookService.create(request));
        verify(bookRepository, never()).save(any(BookEntity.class));
    }
}
