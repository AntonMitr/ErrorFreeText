package com.mitorsh.errorfreetext.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.mitorsh.errorfreetext.model.dto.CreateTaskRequest;
import com.mitorsh.errorfreetext.error.NotFoundException;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.mitorsh.errorfreetext.model.TaskLanguage;
import com.mitorsh.errorfreetext.model.TaskStatus;
import com.mitorsh.errorfreetext.model.TextCorrectionTaskEntity;
import com.mitorsh.errorfreetext.model.dto.TaskStatusResponse;
import org.junit.jupiter.api.Test;

class TextCorrectionTaskServiceTest {

    private final TextCorrectionTaskRepository taskRepository = mock(TextCorrectionTaskRepository.class);
    private final TextCorrectionTaskService taskService = new TextCorrectionTaskService(taskRepository);

    @Test
    void shouldThrowWhenTaskNotFound() {
        UUID taskId = UUID.randomUUID();
        given(taskRepository.findById(taskId)).willReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskStatusResponse(taskId))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(taskId.toString());
    }

    @Test
    void shouldReturnTaskStatusResponse() {
        UUID taskId = UUID.randomUUID();
        TextCorrectionTaskEntity task = new TextCorrectionTaskEntity(
                taskId,
                TaskLanguage.RU,
                TaskStatus.DONE,
                "orig",
                "corr",
                null,
                Instant.now(),
                Instant.now()
        );
        given(taskRepository.findById(taskId)).willReturn(Optional.of(task));

        TaskStatusResponse taskStatus = taskService.getTaskStatusResponse(taskId);

        assertThat(taskStatus.taskId()).isEqualTo(taskId);
        assertThat(taskStatus.status()).isEqualTo(TaskStatus.DONE);
        assertThat(taskStatus.correctedText()).isEqualTo("corr");
        assertThat(taskStatus.errorMessage()).isNull();
    }

    @Test
    void shouldCreateNewTask() {
        CreateTaskRequest createRequest = new CreateTaskRequest("text", "RU");
        UUID taskId = taskService.create(createRequest);
        assertThat(taskId).isNotNull();
    }
}

