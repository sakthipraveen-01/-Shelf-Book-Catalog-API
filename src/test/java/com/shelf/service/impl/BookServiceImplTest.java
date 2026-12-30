package com.shelf.service.impl;

import com.shelf.dto.request.BookRequest;
import com.shelf.dto.response.BookResponse;
import com.shelf.dto.response.PagedResponse;
import com.shelf.entity.Book;
import com.shelf.exception.DuplicateIsbnException;
import com.shelf.exception.ResourceNotFoundException;
import com.shelf.mapper.BookMapper;
import com.shelf.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Spy
    private BookMapper bookMapper = new BookMapper();

    @InjectMocks
    private BookServiceImpl bookService;

    private Book sampleBook;
    private BookRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleBook = Book.builder()
                .id(1L)
                .title("Spring Boot in Action")
                .author("Craig Walls")
                .isbn("9781617292545")
                .category("Programming")
                .description("Comprehensive Spring Boot guide")
                .price(new BigDecimal("44.99"))
                .publishedDate(LocalDate.of(2016, 1, 3))
                .available(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        sampleRequest = BookRequest.builder()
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
    void createBook_Success() {
        when(bookRepository.existsByIsbn("9781617292545")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(sampleBook);

        BookResponse response = bookService.createBook(sampleRequest);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Spring Boot in Action");
        assertThat(response.getIsbn()).isEqualTo("9781617292545");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void createBook_DuplicateIsbn_ThrowsException() {
        when(bookRepository.existsByIsbn("9781617292545")).thenReturn(true);

        assertThatThrownBy(() -> bookService.createBook(sampleRequest))
                .isInstanceOf(DuplicateIsbnException.class)
                .hasMessageContaining("9781617292545");

        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void getBookById_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        BookResponse response = bookService.getBookById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getAuthor()).isEqualTo("Craig Walls");
    }

    @Test
    void getBookById_NotFound_ThrowsException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateBook_Success() {
        BookRequest updateRequest = BookRequest.builder()
                .title("Spring Boot in Action - 2nd Ed")
                .author("Craig Walls")
                .isbn("9781617292545")
                .category("Programming")
                .description("Updated edition")
                .price(new BigDecimal("49.99"))
                .publishedDate(LocalDate.of(2020, 5, 1))
                .available(false)
                .build();

        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.existsByIsbnAndIdNot("9781617292545", 1L)).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookResponse response = bookService.updateBook(1L, updateRequest);

        assertThat(response.getTitle()).isEqualTo("Spring Boot in Action - 2nd Ed");
        assertThat(response.getPrice()).isEqualByComparingTo("49.99");
        assertThat(response.getAvailable()).isFalse();
    }

    @Test
    void updateBook_DuplicateIsbn_ThrowsException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.existsByIsbnAndIdNot("9781617292545", 1L)).thenReturn(true);

        assertThatThrownBy(() -> bookService.updateBook(1L, sampleRequest))
                .isInstanceOf(DuplicateIsbnException.class);
    }

    @Test
    void deleteBook_Success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));

        bookService.deleteBook(1L);

        verify(bookRepository).delete(sampleBook);
    }

    @Test
    void deleteBook_NotFound_ThrowsException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.deleteBook(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void searchBooks_Success() {
        Page<Book> page = new PageImpl<>(List.of(sampleBook));
        when(bookRepository.searchByKeyword(eq("spring"), any(Pageable.class))).thenReturn(page);

        PagedResponse<BookResponse> result = bookService.searchBooks("spring", 0, 10, "title", "asc");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Spring Boot in Action");
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void getBooksByCategory_Success() {
        Page<Book> page = new PageImpl<>(List.of(sampleBook));
        when(bookRepository.findByCategoryIgnoreCase(eq("Programming"), any(Pageable.class))).thenReturn(page);

        PagedResponse<BookResponse> result = bookService.getBooksByCategory("Programming", 0, 10, "title", "asc");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCategory()).isEqualTo("Programming");
    }

    @Test
    void getBooksByAvailability_Success() {
        Page<Book> page = new PageImpl<>(List.of(sampleBook));
        when(bookRepository.findByAvailable(eq(true), any(Pageable.class))).thenReturn(page);

        PagedResponse<BookResponse> result = bookService.getBooksByAvailability(true, 0, 10, "id", "asc");

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getAvailable()).isTrue();
    }

    @Test
    void getBookByIsbn_Success() {
        when(bookRepository.findByIsbn("9781617292545")).thenReturn(Optional.of(sampleBook));

        BookResponse response = bookService.getBookByIsbn("9781617292545");

        assertThat(response.getIsbn()).isEqualTo("9781617292545");
    }
}
