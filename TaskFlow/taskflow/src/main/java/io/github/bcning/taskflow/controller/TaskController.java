package io.github.bcning.taskflow.controller;

import io.github.bcning.taskflow.dto.TaskCreateRequest;
import io.github.bcning.taskflow.dto.TaskNoteRequest;
import io.github.bcning.taskflow.dto.TaskStatusRequest;
import io.github.bcning.taskflow.dto.TaskUpdateRequest;
import io.github.bcning.taskflow.entity.Task;
import io.github.bcning.taskflow.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<Task> listTasks(
            @RequestParam(defaultValue = "all") String status) {
        return taskService.listTasks(status);
    }

    @GetMapping("/{id}")
    public Task findById(@PathVariable long id) {
        return taskService.findById(id);
    }

    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskCreateRequest request) {
        Task task = taskService.create(request.getTitle());

        return ResponseEntity
                .created(URI.create("/api/tasks/" + task.getId()))
                .body(task);
    }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable long id,
                           @Valid @RequestBody TaskUpdateRequest request) {
        return taskService.update(id, request.getTitle());
    }

    @PatchMapping("/{id}/status")
    public Task updateStatus(@PathVariable long id,
                             @Valid @RequestBody TaskStatusRequest request) {
        return taskService.updateStatus(id, request.getCompleted());
    }

    @PatchMapping("/{id}/note")
    public Task updateNote(@PathVariable long id,
                           @Valid @RequestBody TaskNoteRequest request) {
        return taskService.updateNote(id, request.getNote());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable long id) {
        taskService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
