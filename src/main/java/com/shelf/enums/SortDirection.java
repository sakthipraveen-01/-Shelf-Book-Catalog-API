package com.shelf.enums;

import org.springframework.data.domain.Sort;

public enum SortDirection {
    ASC,
    DESC;

    public static Sort.Direction toSpringDirection(String direction) {
        if (direction == null || direction.isBlank()) {
            return Sort.Direction.ASC;
        }
        return "desc".equalsIgnoreCase(direction.trim())
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
    }
}
