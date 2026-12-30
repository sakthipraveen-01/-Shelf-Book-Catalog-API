package com.shelf.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Book catalog response payload")
public class BookResponse {

    @Schema(description = "Unique book ID", example = "1")
    private Long id;

    @Schema(description = "Title of the book", example = "Spring Boot in Action")
    private String title;

    @Schema(description = "Author of the book", example = "Craig Walls")
    private String author;

    @Schema(description = "Unique ISBN identifier", example = "9781617292545")
    private String isbn;

    @Schema(description = "Book category", example = "Programming")
    private String category;

    @Schema(description = "Detailed summary of the book")
    private String description;

    @Schema(description = "Price of the book", example = "44.99")
    private BigDecimal price;

    @Schema(description = "Publication date", example = "2016-01-03")
    private LocalDate publishedDate;

    @Schema(description = "Availability status", example = "true")
    private Boolean available;

    @Schema(description = "Timestamp when the record was created")
    private LocalDateTime createdAt;

    @Schema(description = "Timestamp when the record was last updated")
    private LocalDateTime updatedAt;
}
