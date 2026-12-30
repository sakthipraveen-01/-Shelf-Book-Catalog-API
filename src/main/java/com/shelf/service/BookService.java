package com.shelf.service;

import com.shelf.dto.request.BookRequest;
import com.shelf.dto.response.BookResponse;
import com.shelf.dto.response.PagedResponse;

public interface BookService {

    BookResponse createBook(BookRequest request);

    PagedResponse<BookResponse> getAllBooks(int page, int size, String sortBy, String direction);

    BookResponse getBookById(Long id);

    BookResponse updateBook(Long id, BookRequest request);

    void deleteBook(Long id);

    PagedResponse<BookResponse> searchBooks(String keyword, int page, int size, String sortBy, String direction);

    PagedResponse<BookResponse> getBooksByCategory(String category, int page, int size, String sortBy, String direction);

    PagedResponse<BookResponse> getBooksByAvailability(Boolean available, int page, int size, String sortBy, String direction);

    BookResponse getBookByIsbn(String isbn);
}
