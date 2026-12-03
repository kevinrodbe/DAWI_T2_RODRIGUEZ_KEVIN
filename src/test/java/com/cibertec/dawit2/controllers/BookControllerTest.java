package com.cibertec.dawit2.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.cibertec.dawit2.dtos.BookRequestDTO;
import com.cibertec.dawit2.dtos.BookResponseDTO;
import com.cibertec.dawit2.dtos.ReservationRequestDTO;
import com.cibertec.dawit2.exceptions.DuplicateIsbnException;
import com.cibertec.dawit2.exceptions.InvalidQuantityException;
import com.cibertec.dawit2.exceptions.OutOfStockException;
import com.cibertec.dawit2.exceptions.ResourceNotFoundException;
import com.cibertec.dawit2.services.IBookService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BookController.class)
class BookControllerTest {

    private static final String BASE_URL = "/api/libros";
    private static final String VALID_BODY = """
            {"titulo":"Clean Code","autor":"Robert C. Martin","isbn":"9780132350884","stock":10}
            """;

    private final MockMvc mockMvc;

    @MockitoBean
    private IBookService bookService;

    BookControllerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    private BookResponseDTO book() {
        return BookResponseDTO.builder()
                .id(1L)
                .title("Clean Code")
                .author("Robert C. Martin")
                .isbn("9780132350884")
                .stock(10)
                .build();
    }

    @Test
    void findAll_returns200() throws Exception {
        when(bookService.findAll()).thenReturn(List.of(book()));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Clean Code"))
                .andExpect(jsonPath("$[0].autor").value("Robert C. Martin"));
    }

    @Test
    void findById_returns200() throws Exception {
        when(bookService.findById(1L)).thenReturn(book());

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.isbn").value("9780132350884"));
    }

    @Test
    void findById_returns404() throws Exception {
        when(bookService.findById(99L)).thenThrow(new ResourceNotFoundException("Libro no encontrado: 99"));

        mockMvc.perform(get(BASE_URL + "/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value(BASE_URL + "/99"));
    }

    @Test
    void findById_withNonNumericId_returns400() throws Exception {
        mockMvc.perform(get(BASE_URL + "/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_returns201() throws Exception {
        when(bookService.create(any(BookRequestDTO.class))).thenReturn(book());

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void create_withInvalidIsbn_returns400() throws Exception {
        String body = """
                {"titulo":"Clean Code","autor":"Robert C. Martin","isbn":"123","stock":10}
                """;

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El ISBN debe tener exactamente 13 dígitos"));
    }

    @Test
    void create_withMissingFields_returns400() throws Exception {
        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_withNegativeStock_returns400() throws Exception {
        String body = """
                {"titulo":"Clean Code","autor":"Robert C. Martin","isbn":"9780132350884","stock":-1}
                """;

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void create_withMalformedJson_returns400() throws Exception {
        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content("{bad"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("El cuerpo de la petición es inválido"));
    }

    @Test
    void create_withDuplicateIsbn_returns409() throws Exception {
        when(bookService.create(any(BookRequestDTO.class)))
                .thenThrow(new DuplicateIsbnException("El ISBN ya está registrado"));

        mockMvc.perform(post(BASE_URL).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void update_returns200() throws Exception {
        when(bookService.update(eq(1L), any(BookRequestDTO.class))).thenReturn(book());

        mockMvc.perform(put(BASE_URL + "/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Clean Code"));
    }

    @Test
    void update_withInvalidBody_returns400() throws Exception {
        mockMvc.perform(put(BASE_URL + "/1").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void update_returns404() throws Exception {
        when(bookService.update(eq(99L), any(BookRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Libro no encontrado"));

        mockMvc.perform(put(BASE_URL + "/99").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound());
    }

    @Test
    void update_withIsbnOfAnotherBook_returns409() throws Exception {
        when(bookService.update(eq(1L), any(BookRequestDTO.class)))
                .thenThrow(new DuplicateIsbnException("El ISBN pertenece a otro libro"));

        mockMvc.perform(put(BASE_URL + "/1").contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict());
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(bookService).delete(1L);
    }

    @Test
    void delete_returns404() throws Exception {
        doThrow(new ResourceNotFoundException("Libro no encontrado")).when(bookService).delete(99L);

        mockMvc.perform(delete(BASE_URL + "/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void reserve_returns200() throws Exception {
        when(bookService.reserve(eq(1L), any(ReservationRequestDTO.class))).thenReturn(book());

        mockMvc.perform(post(BASE_URL + "/1/reservas").contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void reserve_withoutQuantity_returns400() throws Exception {
        mockMvc.perform(post(BASE_URL + "/1/reservas").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reserve_withInvalidQuantity_returns400() throws Exception {
        when(bookService.reserve(eq(1L), any(ReservationRequestDTO.class)))
                .thenThrow(new InvalidQuantityException("La cantidad debe ser mayor que cero"));

        mockMvc.perform(post(BASE_URL + "/1/reservas").contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":-5}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reserve_returns404() throws Exception {
        when(bookService.reserve(eq(99L), any(ReservationRequestDTO.class)))
                .thenThrow(new ResourceNotFoundException("Libro no encontrado"));

        mockMvc.perform(post(BASE_URL + "/99/reservas").contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":1}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void reserve_withoutStock_returns409() throws Exception {
        when(bookService.reserve(eq(1L), any(ReservationRequestDTO.class)))
                .thenThrow(new OutOfStockException("No hay stock disponible"));

        mockMvc.perform(post(BASE_URL + "/1/reservas").contentType(MediaType.APPLICATION_JSON).content("{\"cantidad\":1}"))
                .andExpect(status().isConflict());
    }
}
