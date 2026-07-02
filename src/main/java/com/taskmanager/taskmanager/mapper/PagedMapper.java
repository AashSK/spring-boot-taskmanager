package com.taskmanager.taskmanager.mapper;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.dto.PagedResponse;

@Component
public class PagedMapper {

    public <T> PagedResponse<T> toResponse(Page<T> page) {
        return PagedResponse.<T>builder()
                .content(page.getContent())
                .currentPage(page.getNumber())
                .totalItems(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }

}
