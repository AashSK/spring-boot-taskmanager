package com.taskmanager.taskmanager.dto;

import java.util.List;

import lombok.Builder;

@Builder
public record PagedResponse<T>(
                List<T> content,
                int currentPage,
                long totalItems,
                int totalPages,
                boolean hasNext,
                boolean hasPrevious) {

}
