package com.mitorsh.errorfreetext.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.mitorsh.errorfreetext.error.NotFoundException;
import com.mitorsh.errorfreetext.model.TaskStatus;
import com.mitorsh.errorfreetext.model.dto.CreateTaskRequest;
import com.mitorsh.errorfreetext.model.dto.TaskStatusResponse;
import com.mitorsh.errorfreetext.service.TextCorrectionTaskService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TextCorrectionTaskService taskService;

    @Test
    void shouldCreateTask() throws Exception {
        UUID taskId = UUID.randomUUID();
        given(taskService.create(any(CreateTaskRequest.class))).willReturn(taskId);

        String requestJson = """
                {
                  "text": "Корректный текст для проверки",
                  "language": "RU"
                }
                """;

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/tasks/" + taskId))
                .andExpect(jsonPath("$.taskId").value(taskId.toString()));
    }

    @Test
    void shouldReturn400ForBadRequest() throws Exception {
        String badRequestJson = """
                {
                  "text": "",
                  "language": "XX"
                }
                """;

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badRequestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(40001))
                .andExpect(jsonPath("$.errorMessage").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/tasks"));
    }

    @Test
    void shouldReturnTaskStatus() throws Exception {
        UUID taskId = UUID.randomUUID();
        TaskStatusResponse task = new TaskStatusResponse(taskId, TaskStatus.DONE, "corrected", null);
        given(taskService.getTaskStatusResponse(taskId)).willReturn(task);

        mockMvc.perform(get("/tasks/{id}", taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(taskId.toString()))
                .andExpect(jsonPath("$.status").value(TaskStatus.DONE.name()))
                .andExpect(jsonPath("$.correctedText").value("corrected"))
                .andExpect(jsonPath("$.errorMessage").doesNotExist());
    }

    @Test
    void shouldReturn404WhenTaskNotFound() throws Exception {
        UUID taskId = UUID.randomUUID();
        given(taskService.getTaskStatusResponse(taskId)).willThrow(new NotFoundException("Task with id: " + taskId + " not found"));

        mockMvc.perform(get("/tasks/{id}", taskId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(40401))
                .andExpect(jsonPath("$.errorMessage").value("Task with id: " + taskId + " not found"))
                .andExpect(jsonPath("$.path").value("/tasks/" + taskId));
    }
}

