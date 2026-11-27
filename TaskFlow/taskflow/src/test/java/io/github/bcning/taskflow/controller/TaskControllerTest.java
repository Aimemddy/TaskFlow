package io.github.bcning.taskflow.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import io.github.bcning.taskflow.entity.Task;
import io.github.bcning.taskflow.service.TaskService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskService taskService;

    @Test
    void findById_shouldReturn404WhenMissing() throws Exception {
        mockMvc.perform(get("/api/tasks/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findById_shouldReturn400WhenIdIsNotNumber() throws Exception {
        mockMvc.perform(get("/api/tasks/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listTasks_shouldReturn400WhenStatusIsUnknown() throws Exception {
        mockMvc.perform(get("/api/tasks").param("status", "done"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void wrongMethod_shouldReturn405() throws Exception {
        mockMvc.perform(post("/api/tasks/1"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    void nonJsonBody_shouldReturn415() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isUnsupportedMediaType());
    }

    @Test
    @Transactional
    void updateNote_shouldReturnUpdatedTask() throws Exception {
        Task task = taskService.create("测试备注接口");

        mockMvc.perform(patch("/api/tasks/{id}/note", task.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"note\":\"接口备注\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.note").value("接口备注"));
    }

    @Test
    void unknownPath_shouldReturn404() throws Exception {
        mockMvc.perform(get("/api/nope"))
                .andExpect(status().isNotFound());
    }
}
