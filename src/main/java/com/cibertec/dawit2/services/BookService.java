package com.cibertec.dawit2.services;

import com.cibertec.dawit2.dtos.BookRequestDTO;
import com.cibertec.dawit2.dtos.BookResponseDTO;
import com.cibertec.dawit2.dtos.ReservationRequestDTO;
import com.cibertec.dawit2.entity.BookEntity;
import com.cibertec.dawit2.exceptions.DuplicateIsbnException;
import com.cibertec.dawit2.exceptions.InsufficientStockException;
import com.cibertec.dawit2.exceptions.InvalidQuantityException;
import com.cibertec.dawit2.exceptions.OutOfStockException;
import com.cibertec.dawit2.exceptions.ResourceNotFoundException;
import com.cibertec.dawit2.repositories.IBookRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BookService implements IBookService {

    private final IBookRepository bookRepository;

    @Override
    public List<BookResponseDTO> findAll() {
        return bookRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public BookResponseDTO findById(Long id) {
        return toResponse(getBook(id));
    }

    @Override
    public BookResponseDTO create(BookRequestDTO request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateIsbnException("El ISBN ya está registrado: " + request.getIsbn());
        }
        return toResponse(bookRepository.save(toEntity(request)));
    }

    @Override
    public BookResponseDTO update(Long id, BookRequestDTO request) {
        BookEntity book = getBook(id);
        if (bookRepository.existsByIsbnAndOtherId(request.getIsbn(), id)) {
            throw new DuplicateIsbnException("El ISBN pertenece a otro libro: " + request.getIsbn());
        }
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setStock(request.getStock());
        return toResponse(bookRepository.save(book));
    }

    @Override
    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Libro no encontrado: " + id);
        }
        bookRepository.deleteById(id);
    }

    @Override
    public BookResponseDTO reserve(Long id, ReservationRequestDTO request) {
        BookEntity book = getBook(id);
        int quantity = request.getQuantity();
        if (quantity <= 0) {
            throw new InvalidQuantityException("La cantidad debe ser mayor que cero");
        }
        if (book.getStock() == 0) {
            throw new OutOfStockException("No hay stock disponible para el libro: " + id);
        }
        if (quantity > book.getStock()) {
            throw new InsufficientStockException("La cantidad solicitada supera el stock disponible: " + book.getStock());
        }
        book.setStock(book.getStock() - quantity);
        return toResponse(bookRepository.save(book));
    }

    private BookEntity getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Libro no encontrado: " + id));
    }

    private BookEntity toEntity(BookRequestDTO request) {
        return BookEntity.builder()
                .title(request.getTitle())
                .author(request.getAuthor())
                .isbn(request.getIsbn())
                .stock(request.getStock())
                .build();
    }

    private BookResponseDTO toResponse(BookEntity book) {
        return BookResponseDTO.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .stock(book.getStock())
                .build();
    }
}
