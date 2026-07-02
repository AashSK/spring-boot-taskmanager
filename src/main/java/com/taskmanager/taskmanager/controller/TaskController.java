package com.taskmanager.taskmanager.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.taskmanager.taskmanager.dto.PagedResponse;
import com.taskmanager.taskmanager.dto.TaskRequest;
import com.taskmanager.taskmanager.dto.TaskResponse;
import com.taskmanager.taskmanager.mapper.PagedMapper;
//import com.taskmanager.taskmanager.repository.TaskRepository;
import com.taskmanager.taskmanager.service.TaskService;

import jakarta.validation.Valid;

//import java.time.LocalDateTime;
//import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;
    private final PagedMapper pagedMapper;

    // Old code
    //private List<Task> tasks = new ArrayList<>();
    //private Long nextId = 1L;

    public TaskController(TaskService taskService, PagedMapper pagedMapper) {
        this.taskService = taskService;
        this.pagedMapper = pagedMapper;
    }

    /*
    //return all tasks without pagination
    
    @GetMapping
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks();
        // return tasks;
    } */

    /*
    //return all tasks with pagination and custom Pagination metadat
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllTasksPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
    
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Task> taskPage = taskService.getAllTasks(pageable);
    
        List<TaskResponse> tasks = taskPage.getContent()
                .stream()
                .map(task -> new TaskResponse(
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getCompleted(),
                        task.getCreatedAt()))
                .toList();
    
        Map<String, Object> response = new HashMap<>();
    
        response.put("tasks", tasks);
        response.put("currentPage", taskPage.getNumber());
        response.put("totalItems", taskPage.getTotalElements());
        response.put("totalPages", taskPage.getTotalPages());
        response.put("hasNext", taskPage.hasNext());
        response.put("hasPrevious", taskPage.hasPrevious());
    
        return ResponseEntity.ok(response);
    } */

    /*     
    easier version of pagination without metadata
    @GetMapping
    public Page<TaskResponse> getTasks(Pageable pageable) {
        return taskService.getAllTasks(pageable)
                .map(task -> new TaskResponse(
                        task.getId(),
                        task.getTitle(),
                        task.getDescription(),
                        task.getCompleted(),
                        task.getCreatedAt()));
    } */

    @GetMapping
    public ResponseEntity<PagedResponse<TaskResponse>> getAllTasks(
            /* PageableDefault already has page and size parameters set to 0 and 10 this is just for practice */
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<TaskResponse> page = taskService.getAllTasks(pageable);
        PagedResponse<TaskResponse> pagedResponse = pagedMapper.toResponse(page);

        return ResponseEntity.ok(pagedResponse);
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {

        return taskService.getTaskById(id);

        // return tasks.stream()
        //         .filter(task -> task.getId().equals(id))
        //         .findFirst()
        //         .orElse(null);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest task) {

        TaskResponse savedTask = taskService.createTask(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTask);

        // task.setId(nextId++);
        // task.setCreatedAt(LocalDateTime.now());
        // task.setCompleted(false);
        // tasks.add(task);
        // return task;
    }

    @PutMapping("/{id}")
    public TaskResponse updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest updatedTask) {

        return taskService.updateTask(id, updatedTask);

        // for (Task task : tasks) {
        //     if (task.getId().equals(id)) {
        //         updatedTask.setId(id);
        //         updatedTask.setCreatedAt(task.getCreatedAt());
        //         tasks.set(tasks.indexOf(task), updatedTask);
        //         return updatedTask;
        //     }
        // }
        // return null;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.ok().build();

        //tasks.removeIf(task -> task.getId().equals(id));
    }

    @GetMapping("/completed/{status}")
    public List<TaskResponse> getTasksByCompletionStatus(@PathVariable Boolean status) {
        return taskService.getCompletedTasks(status);
    }

    @GetMapping("/completed-tasks")
    public ResponseEntity<PagedResponse<TaskResponse>> getTasksByCompletionStatus(
            @RequestParam(defaultValue = "true") Boolean status,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<TaskResponse> page = taskService.getCompletedTasks(status, pageable);

        PagedResponse<TaskResponse> pagedResponse = pagedMapper.toResponse(page);

        return ResponseEntity.ok(pagedResponse);
    }

    @GetMapping("/search")
    public ResponseEntity<PagedResponse<TaskResponse>> searchTasks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) Boolean completed,
            @PageableDefault(page = 0, size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<TaskResponse> page;

        if (title != null && completed != null) {
            page = taskService.searchTaskByTitleAndCompletion(title, completed, pageable);
        } else if (title != null) {
            page = taskService.searchTaskByTitle(title, pageable);
        } else if (completed != null) {
            page = taskService.getCompletedTasks(completed, pageable);
        } else {
            page = taskService.getAllTasks(pageable);
        }

        PagedResponse<TaskResponse> pagedResponse = pagedMapper.toResponse(page);

        return ResponseEntity.ok(pagedResponse);
    }

    @GetMapping("/search-title")
    public List<TaskResponse> searchTaskByTitle(@RequestParam String title) {
        return taskService.searchTaskByTitle(title);
    }

    @GetMapping("/search-paged")
    public ResponseEntity<PagedResponse<TaskResponse>> searchTaskByTitle(
            @RequestParam String title,
            @PageableDefault(sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<TaskResponse> page = taskService.searchTaskByTitle(title, pageable);

        PagedResponse<TaskResponse> pagedResponse = pagedMapper.toResponse(page);

        return ResponseEntity.ok(pagedResponse);
    }

    @GetMapping("search-by-category/{id}")
    public ResponseEntity<List<TaskResponse>> searchTasksByCategory(@PathVariable Long id) {
        List<TaskResponse> tasks = taskService.searchTasksByCategory(id);
        return ResponseEntity.ok(tasks);
    }

}
