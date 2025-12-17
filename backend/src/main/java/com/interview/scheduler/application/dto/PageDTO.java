package com.interview.scheduler.application.dto;

import java.util.List;

/**
 * Generic DTO for cursor-based pagination responses.
 */
public record PageDTO<T>(
    List<T> items,
    Long nextCursor,
    boolean hasMore,
    int pageSize
) {
    public static <T> PageDTO<T> of(List<T> items, Long nextCursor, boolean hasMore, int pageSize) {
        return new PageDTO<>(items, nextCursor, hasMore, pageSize);
    }
    
    public static <T> PageDTO<T> empty(int pageSize) {
        return new PageDTO<>(List.of(), null, false, pageSize);
    }
}
