package com.shelf.controller;

import com.shelf.dto.request.BookRequest;
import com.shelf.dto.response.BookResponse;
import com.shelf.dto.response.PagedResponse;
import com.shelf.exception.DuplicateIsbnException;
import com.shelf.exception.ResourceNotFoundException;
import com.shelf.service.BookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    private BookResponse sampleResponse;
    private BookRequest validRequest;

    @BeforeEach
    void setUp() {
        sampleResponse = BookResponse.builder()
                .id(1L)
                .title("Spring Boot in Action")
                .author("Craig Walls")
                .isbn("9781617292545")
                .category("Programming")
                .description("Comprehensive Spring Boot guide")
                .price(new BigDecimal("44.99"))
                .publishedDate(LocalDate.of(2016, 1, 3))
                .available(true)
                .build();

        validRequest = BookRequest.builder()
                .title("Spring Boot in Action")
                .author("Craig Walls")
                .isbn("9781617292545")
                .category("Programming")
                .description("Comprehensive Spring Boot guide")
                .price(new BigDecimal("44.99"))
                .publishedDate(LocalDate.of(2016, 1, 3))
                .available(true)
                .build();
    }

    @Test
    void createBook_Returns201Created() throws Exception {
        when(bookService.createBook(any(BookRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book created successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.isbn").value("9781617292545"));
    }

    @Test
    void createBook_InvalidInput_Returns400BadRequest() throws Exception {
        BookRequest invalidRequest = BookRequest.builder()
                .title("")
                .author("")
                .isbn("123")
                .category("")
                .price(new BigDecimal("-5.00"))
                .available(null)
                .build();

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.price").exists());
    }

    @Test
    void createBook_DuplicateIsbn_Returns409Conflict() throws Exception {
        when(bookService.createBook(any(BookRequest.class)))
                .thenThrow(new DuplicateIsbnException("A book with ISBN 9781617292545 already exists"));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("A book with ISBN 9781617292545 already exists"));
    }

    @Test
    void getAllBooks_Returns200Ok() throws Exception {
        PagedResponse<BookResponse> paged = PagedResponse.<BookResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();
        when(bookService.getAllBooks(0, 10, "title", "asc")).thenReturn(paged);

        mockMvc.perform(get("/api/books")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "title")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].title").value("Spring Boot in Action"))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void getBookById_Returns200Ok() throws Exception {
        when(bookService.getBookById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    void getBookById_NotFound_Returns404NotFound() throws Exception {
        when(bookService.getBookById(100L))
                .thenThrow(new ResourceNotFoundException("Book not found with id: 100"));

        mockMvc.perform(get("/api/books/100"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Book not found with id: 100"))
                .andExpect(jsonPath("$.path").value("/api/books/100"));
    }

    @Test
    void updateBook_Returns200Ok() throws Exception {
        when(bookService.updateBook(eq(1L), any(BookRequest.class))).thenReturn(sampleResponse);

        mockMvc.perform(put("/api/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book updated successfully"));
    }

    @Test
    void deleteBook_Returns200Ok() throws Exception {
        doNothing().when(bookService).deleteBook(1L);

        mockMvc.perform(delete("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Book deleted successfully"));
    }

    @Test
    void deleteBook_NotFound_Returns404NotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Book not found with id: 55"))
                .when(bookService).deleteBook(55L);

        mockMvc.perform(delete("/api/books/55"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void searchBooks_Returns200Ok() throws Exception {
        PagedResponse<BookResponse> paged = PagedResponse.<BookResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();
        when(bookService.searchBooks("spring", 0, 10, "title", "asc")).thenReturn(paged);

        mockMvc.perform(get("/api/books/search").param("keyword", "spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].title").value("Spring Boot in Action"));
    }

    @Test
    void getBooksByCategory_Returns200Ok() throws Exception {
        PagedResponse<BookResponse> paged = PagedResponse.<BookResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();
        when(bookService.getBooksByCategory("Programming", 0, 10, "title", "asc")).thenReturn(paged);

        mockMvc.perform(get("/api/books/category/Programming"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].category").value("Programming"));
    }

    @Test
    void getBooksByAvailability_Returns200Ok() throws Exception {
        PagedResponse<BookResponse> paged = PagedResponse.<BookResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();
        when(bookService.getBooksByAvailability(true, 0, 10, "title", "asc")).thenReturn(paged);

        mockMvc.perform(get("/api/books/available").param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].available").value(true));
    }

    @Test
    void getBookByIsbn_Returns200Ok() throws Exception {
        when(bookService.getBookByIsbn("9781617292545")).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/books/isbn/9781617292545"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isbn").value("9781617292545"));
    }
}
