package com.cibertec.dawit2.services;

import com.cibertec.dawit2.dtos.BookRequestDTO;
import com.cibertec.dawit2.dtos.BookResponseDTO;
import com.cibertec.dawit2.dtos.ReservationRequestDTO;
import java.util.List;

public interface IBookService {

    List<BookResponseDTO> findAll();

    BookResponseDTO findById(Long id);

    BookResponseDTO create(BookRequestDTO request);

    BookResponseDTO update(Long id, BookRequestDTO request);

    void delete(Long id);

    BookResponseDTO reserve(Long id, ReservationRequestDTO request);
}
