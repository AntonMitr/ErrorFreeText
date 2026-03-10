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
    private TextCorrectionTaskService service;

    @Test
    void createTaskReturns201WithLocationAndBody() throws Exception {
        UUID id = UUID.randomUUID();
        given(service.create(any(CreateTaskRequest.class))).willReturn(id);

        String body = """
                {
                  "text": "Корректный текст для проверки",
                  "language": "RU"
                }
                """;

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/tasks/" + id))
                .andExpect(jsonPath("$.taskId").value(id.toString()));
    }

    @Test
    void createTaskWithInvalidBodyReturns400() throws Exception {
        String body = """
                {
                  "text": "",
                  "language": "XX"
                }
                """;

        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errorCode").value(40001))
                .andExpect(jsonPath("$.errorMessage").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/tasks"));
    }

    @Test
    void getTaskReturnsStatus() throws Exception {
        UUID id = UUID.randomUUID();
        var response = new TaskStatusResponse(id, TaskStatus.DONE, "corrected", null);
        given(service.get(id)).willReturn(response);

        mockMvc.perform(get("/tasks/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.taskId").value(id.toString()))
                .andExpect(jsonPath("$.status").value(TaskStatus.DONE.name()))
                .andExpect(jsonPath("$.correctedText").value("corrected"))
                .andExpect(jsonPath("$.errorMessage").doesNotExist());
    }

    @Test
    void getTaskNotFoundReturns404() throws Exception {
        UUID id = UUID.randomUUID();
        given(service.get(id)).willThrow(new NotFoundException("Task with id: " + id + " not found"));

        mockMvc.perform(get("/tasks/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.errorCode").value(40401))
                .andExpect(jsonPath("$.errorMessage").value("Task with id: " + id + " not found"))
                .andExpect(jsonPath("$.path").value("/tasks/" + id));
    }
}

