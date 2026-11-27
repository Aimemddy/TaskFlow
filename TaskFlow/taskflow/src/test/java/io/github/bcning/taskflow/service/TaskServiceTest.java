package io.github.bcning.taskflow.service;

import io.github.bcning.taskflow.entity.Task;
import io.github.bcning.taskflow.exception.TaskNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class TaskServiceTest {

    @Autowired
    private TaskService taskService;

    @Test
    void findById_shouldThrowWhenMissing() {
        assertThrows(TaskNotFoundException.class, () -> taskService.findById(999));
    }

    @Test
    void create_shouldRejectBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> taskService.create("   "));
    }

    @Test
    @Transactional
    void create_shouldTrimTitleAndDefaultToIncomplete() {
        Task task = taskService.create("  测试创建任务  ");

        assertNotNull(task.getId());
        assertEquals("测试创建任务", task.getTitle());
        assertFalse(task.isCompleted());
    }

    @Test
    @Transactional
    void updateTitle_shouldTrimTitle() {
        Task created = taskService.create("旧标题");

        Task task = taskService.update(created.getId(), "  更新后的标题  ");

        assertEquals("更新后的标题", task.getTitle());
    }

    @Test
    @Transactional
    void updateTitle_shouldRejectBlankTitle() {
        Task created = taskService.create("测试任务");

        assertThrows(IllegalArgumentException.class,
                () -> taskService.update(created.getId(), "   "));
    }

    @Test
    @Transactional
    void updateTitle_shouldRejectTooLongTitle() {
        Task created = taskService.create("测试任务");
        String tooLongTitle = "a".repeat(201);

        assertThrows(IllegalArgumentException.class,
                () -> taskService.update(created.getId(), tooLongTitle));
    }

    @Test
    void updateTitle_shouldThrowWhenMissing() {
        assertThrows(TaskNotFoundException.class,
                () -> taskService.update(999, "新标题"));
    }

    @Test
    @Transactional
    void updateStatus_shouldUpdateCompleted() {
        Task created = taskService.create("测试状态任务");

        Task task = taskService.updateStatus(created.getId(), true);

        assertTrue(task.isCompleted());
    }

    @Test
    void updateStatus_shouldThrowWhenMissing() {
        assertThrows(TaskNotFoundException.class,
                () -> taskService.updateStatus(999, true));
    }

    @Test
    @Transactional
    void updateNote_shouldTrimNote() {
        Task created = taskService.create("测试备注任务");

        Task task = taskService.updateNote(created.getId(), "  备注内容  ");

        assertEquals("备注内容", task.getNote());
    }

    @Test
    void updateNote_shouldThrowWhenMissing() {
        assertThrows(TaskNotFoundException.class,
                () -> taskService.updateNote(999, "备注"));
    }

    @Test
    @Transactional
    void updateNote_shouldRejectTooLongNote() {
        Task created = taskService.create("测试备注任务");
        String tooLongNote = "a".repeat(1001);

        assertThrows(IllegalArgumentException.class,
                () -> taskService.updateNote(created.getId(), tooLongNote));
    }

    @Test
    @Transactional
    void delete_shouldRemoveTask() {
        Task task = taskService.create("待删除任务");
        long id = task.getId();

        taskService.delete(id);

        assertThrows(TaskNotFoundException.class, () -> taskService.findById(id));
    }

    @Test
    void delete_shouldThrowWhenMissing() {
        assertThrows(TaskNotFoundException.class,
                () -> taskService.delete(999));
    }

    @Test
    @Transactional
    void listTasks_shouldReturnAll() {
        Task created = taskService.create("测试全部任务");

        List<Task> tasks = taskService.listTasks("all");

        assertTrue(tasks.stream().anyMatch(t -> t.getId() == created.getId()));
    }

    @Test
    @Transactional
    void listTasks_shouldReturnActiveTasks() {
        Task created = taskService.create("测试未完成任务");

        List<Task> tasks = taskService.listTasks("active");

        assertFalse(tasks.isEmpty());
        assertTrue(tasks.stream().noneMatch(Task::isCompleted));
        assertTrue(tasks.stream().anyMatch(t -> t.getId() == created.getId()));
    }

    @Test
    @Transactional
    void listTasks_shouldReturnCompletedTasks() {
        Task created = taskService.create("测试已完成任务");
        taskService.updateStatus(created.getId(), true);

        List<Task> tasks = taskService.listTasks("completed");

        assertFalse(tasks.isEmpty());
        assertTrue(tasks.stream().allMatch(Task::isCompleted));
        assertTrue(tasks.stream().anyMatch(t -> t.getId() == created.getId()));
    }

    @Test
    void listTasks_shouldRejectUnknownStatus() {
        assertThrows(IllegalArgumentException.class,
                () -> taskService.listTasks("done"));
    }

    @Test
    void listTasks_shouldTreatNullAndBlankAsAll() {
        int allSize = taskService.listTasks("all").size();

        assertEquals(allSize, taskService.listTasks(null).size());
        assertEquals(allSize, taskService.listTasks("   ").size());
    }
}
