package com.shelf.service.impl;

import com.shelf.dto.request.BookRequest;
import com.shelf.dto.response.BookResponse;
import com.shelf.dto.response.PagedResponse;
import com.shelf.entity.Book;
import com.shelf.enums.SortDirection;
import com.shelf.exception.DuplicateIsbnException;
import com.shelf.exception.ResourceNotFoundException;
import com.shelf.mapper.BookMapper;
import com.shelf.repository.BookRepository;
import com.shelf.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "title", "author", "isbn", "category",
            "price", "publishedDate", "available", "createdAt", "updatedAt"
    );

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional
    public BookResponse createBook(BookRequest request) {
        String normalizedIsbn = request.getIsbn().trim();
        if (bookRepository.existsByIsbn(normalizedIsbn)) {
            throw new DuplicateIsbnException("A book with ISBN " + normalizedIsbn + " already exists");
        }

        Book book = bookMapper.toEntity(request);
        Book savedBook = bookRepository.save(book);
        return bookMapper.toResponse(savedBook);
    }

    @Override
    public PagedResponse<BookResponse> getAllBooks(int page, int size, String sortBy, String direction) {
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<BookResponse> result = bookRepository.findAll(pageable).map(bookMapper::toResponse);
        return PagedResponse.from(result);
    }

    @Override
    public BookResponse getBookById(Long id) {
        Book book = findBookOrThrow(id);
        return bookMapper.toResponse(book);
    }

    @Override
    @Transactional
    public BookResponse updateBook(Long id, BookRequest request) {
        Book existingBook = findBookOrThrow(id);
        String normalizedIsbn = request.getIsbn().trim();

        if (bookRepository.existsByIsbnAndIdNot(normalizedIsbn, id)) {
            throw new DuplicateIsbnException("Another book with ISBN " + normalizedIsbn + " already exists");
        }

        bookMapper.updateEntity(existingBook, request);
        Book updatedBook = bookRepository.save(existingBook);
        return bookMapper.toResponse(updatedBook);
    }

    @Override
    @Transactional
    public void deleteBook(Long id) {
        Book existingBook = findBookOrThrow(id);
        bookRepository.delete(existingBook);
    }

    @Override
    public PagedResponse<BookResponse> searchBooks(String keyword, int page, int size, String sortBy, String direction) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword must not be empty");
        }
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<BookResponse> result = bookRepository.searchByKeyword(keyword.trim(), pageable)
                .map(bookMapper::toResponse);
        return PagedResponse.from(result);
    }

    @Override
    public PagedResponse<BookResponse> getBooksByCategory(String category, int page, int size, String sortBy, String direction) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Category must not be empty");
        }
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<BookResponse> result = bookRepository.findByCategoryIgnoreCase(category.trim(), pageable)
                .map(bookMapper::toResponse);
        return PagedResponse.from(result);
    }

    @Override
    public PagedResponse<BookResponse> getBooksByAvailability(Boolean available, int page, int size, String sortBy, String direction) {
        if (available == null) {
            throw new IllegalArgumentException("Availability parameter must not be null");
        }
        Pageable pageable = buildPageable(page, size, sortBy, direction);
        Page<BookResponse> result = bookRepository.findByAvailable(available, pageable)
                .map(bookMapper::toResponse);
        return PagedResponse.from(result);
    }

    @Override
    public BookResponse getBookByIsbn(String isbn) {
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN must not be empty");
        }
        String normalizedIsbn = isbn.trim();
        Book book = bookRepository.findByIsbn(normalizedIsbn)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ISBN: " + normalizedIsbn));
        return bookMapper.toResponse(book);
    }

    private Book findBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String direction) {
        if (page < 0) {
            throw new IllegalArgumentException("Page index must not be less than zero");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }
        String sortField = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new IllegalArgumentException("Invalid sort field: " + sortField);
        }
        Sort.Direction sortDirection = SortDirection.toSpringDirection(direction);
        return PageRequest.of(page, size, Sort.by(sortDirection, sortField));
    }
}
