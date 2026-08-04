package com.sample.dto;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;

@Serdeable
public record PagedResult<T>(
        List<T> content,
        long totalElements,
        int page,
        int size,
        int totalPages
) {
}
