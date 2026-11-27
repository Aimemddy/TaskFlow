package io.github.bcning.taskflow.repository;

import io.github.bcning.taskflow.entity.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void findAll_shouldReturnTasksInCreatedOrder() {
        List<Task> tasks = taskRepository.findAll();

        List<Task> sorted = tasks.stream()
                .sorted(Comparator.comparing(Task::getCreatedAt)
                        .thenComparing(Task::getId))
                .toList();

        assertEquals(sorted, tasks);
    }

    @Test
    @Transactional
    void findById_shouldReturnTask() {
        long id = taskRepository.insert("测试详情任务");

        Optional<Task> task = taskRepository.findById(id);

        assertTrue(task.isPresent());
        assertEquals("测试详情任务", task.get().getTitle());
    }

    @Test
    void findById_shouldReturnEmptyWhenMissing() {
        Optional<Task> task = taskRepository.findById(999);

        assertTrue(task.isEmpty());
    }

    @Test
    @Transactional
    void insert_shouldInsertTask() {
        long id = taskRepository.insert("学习 Spring Boot");

        Optional<Task> task = taskRepository.findById(id);

        assertTrue(task.isPresent());
        assertEquals("学习 Spring Boot", task.get().getTitle());
        assertFalse(task.get().isCompleted());
    }

    @Test
    @Transactional
    void updateTitle_shouldUpdateTask() {
        long id = taskRepository.insert("旧标题");
        Task before = taskRepository.findById(id).orElseThrow();

        int updated = taskRepository.update(id, "新标题");

        Task after = taskRepository.findById(id).orElseThrow();

        assertEquals(1, updated);
        assertEquals("新标题", after.getTitle());
        assertEquals(before.getCreatedAt(), after.getCreatedAt());
        assertFalse(after.getUpdatedAt().isBefore(before.getUpdatedAt()));
    }

    @Test
    @Transactional
    void updateCompleted_shouldToggleStatus() {
        long id = taskRepository.insert("测试状态任务");

        int updated = taskRepository.updateCompleted(id, true);

        Task after = taskRepository.findById(id).orElseThrow();

        assertEquals(1, updated);
        assertTrue(after.isCompleted());
    }

    @Test
    @Transactional
    void updateNote_shouldUpdateNote() {
        long id = taskRepository.insert("测试备注任务");

        int updated = taskRepository.updateNote(id, "这是任务备注");

        Task after = taskRepository.findById(id).orElseThrow();

        assertEquals(1, updated);
        assertEquals("这是任务备注", after.getNote());
    }

    @Test
    @Transactional
    void deleteById_shouldDeleteTask() {
        long id = taskRepository.insert("待删除任务");

        assertTrue(taskRepository.findById(id).isPresent());

        int deleted = taskRepository.deleteById(id);

        assertEquals(1, deleted);
        assertTrue(taskRepository.findById(id).isEmpty());
    }

    @Test
    void deleteById_shouldReturnZeroWhenMissing() {
        int deleted = taskRepository.deleteById(999);

        assertEquals(0, deleted);
    }

    @Test
    @Transactional
    void findByCompleted_shouldReturnOnlyIncompleteTasks() {
        long id = taskRepository.insert("测试未完成任务");

        List<Task> tasks = taskRepository.findByCompleted(false);

        assertTrue(tasks.stream().anyMatch(t -> t.getId() == id));
        tasks.forEach(t -> assertFalse(t.isCompleted()));

        List<Task> completed = taskRepository.findByCompleted(true);
        assertTrue(completed.stream().noneMatch(t -> t.getId() == id));
    }

    @Test
    @Transactional
    void findByCompleted_shouldReturnOnlyCompletedTasks() {
        long id = taskRepository.insert("测试已完成任务");
        taskRepository.updateCompleted(id, true);

        List<Task> tasks = taskRepository.findByCompleted(true);

        assertTrue(tasks.stream().anyMatch(t -> t.getId() == id));
        tasks.forEach(t -> assertTrue(t.isCompleted()));

        List<Task> active = taskRepository.findByCompleted(false);
        assertTrue(active.stream().noneMatch(t -> t.getId() == id));
    }
}
