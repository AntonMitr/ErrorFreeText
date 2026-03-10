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
import org.junit.jupiter.api.Test;

class TextCorrectionTaskServiceTest {

    private final TextCorrectionTaskRepository repository = mock(TextCorrectionTaskRepository.class);
    private final TextCorrectionTaskService service = new TextCorrectionTaskService(repository);

    @Test
    void getThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        given(repository.findById(id)).willReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void getReturnsStatusResponse() {
        UUID id = UUID.randomUUID();
        var entity = new TextCorrectionTaskEntity(
                id,
                TaskLanguage.RU,
                TaskStatus.DONE,
                "orig",
                "corr",
                null,
                Instant.now(),
                Instant.now()
        );
        given(repository.findById(id)).willReturn(Optional.of(entity));

        var response = service.get(id);

        assertThat(response.taskId()).isEqualTo(id);
        assertThat(response.status()).isEqualTo(TaskStatus.DONE);
        assertThat(response.correctedText()).isEqualTo("corr");
        assertThat(response.errorMessage()).isNull();
    }

    @Test
    void createPersistsNewTask() {
        var request = new CreateTaskRequest("text", "RU");
        UUID id = service.create(request);
        assertThat(id).isNotNull();
    }
}

