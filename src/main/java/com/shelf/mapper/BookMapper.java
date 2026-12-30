package com.shelf.mapper;

import com.shelf.dto.request.BookRequest;
import com.shelf.dto.response.BookResponse;
import com.shelf.entity.Book;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public Book toEntity(BookRequest request) {
        return Book.builder()
                .title(request.getTitle().trim())
                .author(request.getAuthor().trim())
                .isbn(request.getIsbn().trim())
                .category(request.getCategory().trim())
                .description(request.getDescription() != null ? request.getDescription().trim() : null)
                .price(request.getPrice())
                .publishedDate(request.getPublishedDate())
                .available(request.getAvailable())
                .build();
    }

    public BookResponse toResponse(Book book) {
        return BookResponse.builder()
                .id(book.getId())
                .title(book.getTitle())
                .author(book.getAuthor())
                .isbn(book.getIsbn())
                .category(book.getCategory())
                .description(book.getDescription())
                .price(book.getPrice())
                .publishedDate(book.getPublishedDate())
                .available(book.getAvailable())
                .createdAt(book.getCreatedAt())
                .updatedAt(book.getUpdatedAt())
                .build();
    }

    public void updateEntity(Book book, BookRequest request) {
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setIsbn(request.getIsbn().trim());
        book.setCategory(request.getCategory().trim());
        book.setDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        book.setPrice(request.getPrice());
        book.setPublishedDate(request.getPublishedDate());
        book.setAvailable(request.getAvailable());
    }
}
