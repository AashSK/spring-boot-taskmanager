package com.taskmanager.taskmanager.mapper;

import org.springframework.stereotype.Component;

import com.taskmanager.taskmanager.dto.CategoryResponse;
import com.taskmanager.taskmanager.dto.TaskRequest;
import com.taskmanager.taskmanager.dto.TaskResponse;
import com.taskmanager.taskmanager.entity.Category;
import com.taskmanager.taskmanager.entity.Task;
import com.taskmanager.taskmanager.service.CategoryService;

@Component
public class TaskMapper {

    private final CategoryService categoryService;

    public TaskMapper(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    public Task toEntity(TaskRequest request) {
        // Mapping logic here
        Category category = null;

        if (request != null && request.categoryId() != null) {
            category = categoryService.findById(request.categoryId());
        }

        return Task.builder()
                .title(request.title())
                .description(request.description())
                .completed(request.completed() != null ? request.completed() : false)
                .category(category)
                .build();
    }

    public TaskResponse toResponse(Task task) {
        // Mapping logic here

        CategoryResponse categoryResponse = null;

        if (task != null && task.getCategory() != null) {
            categoryResponse = CategoryResponse.builder()
                    .categoryId(task.getCategory().getId())
                    .name(task.getCategory().getName())
                    .description(task.getCategory().getDescription())
                    .build();
        }

        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .completed(task.getCompleted())
                .createdAt(task.getCreatedAt())
                .category(categoryResponse)
                .build();
    }

    public void updateEntityFromRequest(Task task, TaskRequest request) {
        // Update entity fields from request
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setCompleted(request.completed());

        if (request.categoryId() != null) {
            task.setCategory(categoryService.findById(request.categoryId()));
        }
    }
}
