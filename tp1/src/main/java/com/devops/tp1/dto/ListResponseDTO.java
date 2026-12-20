package com.devops.tp1.dto;

import java.util.List;

/** Envelope returned by every endpoint producing an array. */
public record ListResponseDTO<T>(
        List<T> data,
        long total,
        int page,
        int limit
) {
}
