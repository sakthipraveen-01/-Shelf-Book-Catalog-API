package com.shelf.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Request payload for creating or updating a book")
public class BookRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Schema(description = "Title of the book", example = "Spring Boot in Action")
    private String title;

    @NotBlank(message = "Author is required")
    @Size(max = 255, message = "Author must not exceed 255 characters")
    @Schema(description = "Author of the book", example = "Craig Walls")
    private String author;

    @NotBlank(message = "ISBN is required")
    @Size(min = 10, max = 20, message = "ISBN must be between 10 and 20 characters")
    @Pattern(regexp = "^[0-9Xx-]+$", message = "ISBN must contain only digits, hyphens, or 'X'")
    @Schema(description = "Unique ISBN identifier", example = "9781617292545")
    private String isbn;

    @NotBlank(message = "Category is required")
    @Size(max = 100, message = "Category must not exceed 100 characters")
    @Schema(description = "Book category or genre", example = "Programming")
    private String category;

    @Size(max = 2000, message = "Description must not exceed 2000 characters")
    @Schema(description = "Detailed summary of the book", example = "A comprehensive guide to building applications with Spring Boot.")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.00", inclusive = true, message = "Price must not be negative")
    @Schema(description = "Price of the book", example = "44.99")
    private BigDecimal price;

    @PastOrPresent(message = "Published date cannot be in the future")
    @Schema(description = "Publication date in YYYY-MM-DD format", example = "2016-01-03")
    private LocalDate publishedDate;

    @NotNull(message = "Availability status is required")
    @Schema(description = "Whether the book is currently available", example = "true")
    private Boolean available;
}
