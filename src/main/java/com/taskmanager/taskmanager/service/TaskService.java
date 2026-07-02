package com.taskmanager.taskmanager.service;

import java.util.List;
//import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.taskmanager.taskmanager.dto.TaskRequest;
import com.taskmanager.taskmanager.dto.TaskResponse;
import com.taskmanager.taskmanager.entity.Task;
import com.taskmanager.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.taskmanager.mapper.TaskMapper;
import com.taskmanager.taskmanager.repository.TaskRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    public Page<TaskResponse> getAllTasks(Pageable pageable) {
        final Page<TaskResponse> pagedTasks = taskRepository.findAll(pageable)
                .map(taskMapper::toResponse);
        return pagedTasks;
    }

    public TaskResponse getTaskById(Long id) {
        Task retrievedTask = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        return taskMapper.toResponse(retrievedTask);
    }

    public TaskResponse createTask(TaskRequest task) {
        Task entityTask = taskMapper.toEntity(task);
        Task savedTask = taskRepository.save(entityTask);
        return taskMapper.toResponse(savedTask);
    }

    public TaskResponse updateTask(Long id, TaskRequest updatedTask) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));

        taskMapper.updateEntityFromRequest(task, updatedTask);
        return taskMapper.toResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        taskRepository.delete(task);
    }

    public List<TaskResponse> getCompletedTasks(boolean status) {
        final List<TaskResponse> completedTasks = taskRepository.findByCompleted(status)
                .stream()
                .map(taskMapper::toResponse)
                .toList();
        return completedTasks;
    }

    public Page<TaskResponse> getCompletedTasks(boolean status, Pageable pageable) {
        final Page<TaskResponse> completedTasks = taskRepository.findByCompleted(status, pageable)
                .map(taskMapper::toResponse);
        return completedTasks;
    }

    public List<TaskResponse> searchTaskByTitle(String title) {
        final List<TaskResponse> tasksByTitle = taskRepository.findByTitleContainingIgnoreCase(title)
                .stream()
                .map(taskMapper::toResponse)
                .toList();
        return tasksByTitle;
    }

    public Page<TaskResponse> searchTaskByTitle(String title, Pageable pageable) {
        final Page<TaskResponse> tasksByTitle = taskRepository.findByTitleContainingIgnoreCase(title, pageable)
                .map(taskMapper::toResponse);
        return tasksByTitle;
    }

    public Page<TaskResponse> searchTaskByTitleAndCompletion(String title, Boolean completed, Pageable pageable) {
        final Page<TaskResponse> tasksByTitleAndCompletion = taskRepository
                .findByTitleContainingAndCompleted(title, completed, pageable)
                .map(taskMapper::toResponse);
        return tasksByTitleAndCompletion;
    }

    public List<TaskResponse> searchTasksByCategory(Long id) {

        final List<TaskResponse> tasks = taskRepository
                .findByCategoryId(id)
                .stream()
                .map(taskMapper::toResponse)
                .toList();
        return tasks;
    }

}