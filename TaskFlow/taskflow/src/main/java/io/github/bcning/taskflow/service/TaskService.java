package io.github.bcning.taskflow.service;

import io.github.bcning.taskflow.entity.Task;
import io.github.bcning.taskflow.exception.TaskNotFoundException;
import io.github.bcning.taskflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public List<Task> listTasks(String status) {
        String normalized = (status == null || status.isBlank()) ? "all" : status.trim();

        return switch (normalized) {
            case "all" -> taskRepository.findAll();
            case "active" -> taskRepository.findByCompleted(false);
            case "completed" -> taskRepository.findByCompleted(true);
            default -> throw new IllegalArgumentException(
                    "status 只能是 all、active 或 completed");
        };
    }

    public Task findById(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("任务 ID 必须为正整数");
        }
        return taskRepository.findById(id)
                .orElseThrow(TaskNotFoundException::new);
    }

    @Transactional
    public Task create(String title) {
        String normalized = normalizeTitle(title);

        long id = taskRepository.insert(normalized);
        return findById(id);
    }

    @Transactional
    public Task update(long id, String title) {
        // 先确认任务存在，不存在时返回 404
        findById(id);

        String normalized = normalizeTitle(title);
        taskRepository.update(id, normalized);

        return findById(id);
    }

    @Transactional
    public Task updateStatus(long id, boolean completed) {
        // 先确认任务存在，不存在时返回 404
        findById(id);

        taskRepository.updateCompleted(id, completed);

        return findById(id);
    }

    @Transactional
    public Task updateNote(long id, String note) {
        // 先确认任务存在，不存在时返回 404
        findById(id);

        taskRepository.updateNote(id, normalizeNote(note));

        return findById(id);
    }

    @Transactional
    public void delete(long id) {
        findById(id);
        taskRepository.deleteById(id);
    }

    private String normalizeNote(String note) {
        String normalized = note == null ? "" : note.trim();

        if (normalized.length() > 1000) {
            throw new IllegalArgumentException("任务备注长度不能超过 1000 个字符");
        }
        return normalized;
    }

    private String normalizeTitle(String title) {
        String normalized = title == null ? "" : title.trim();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("任务标题不能为空");
        }
        if (normalized.length() > 200) {
            throw new IllegalArgumentException("任务标题长度不能超过 200 个字符");
        }
        return normalized;
    }
}
