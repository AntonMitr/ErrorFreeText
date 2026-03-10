package com.mitorsh.errorfreetext.service;

import com.mitorsh.errorfreetext.model.dto.CreateTaskRequest;
import com.mitorsh.errorfreetext.model.dto.TaskStatusResponse;
import com.mitorsh.errorfreetext.error.NotFoundException;
import com.mitorsh.errorfreetext.model.TaskLanguage;
import com.mitorsh.errorfreetext.model.TaskStatus;
import com.mitorsh.errorfreetext.model.TextCorrectionTaskEntity;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TextCorrectionTaskService {

    private final TextCorrectionTaskRepository repository;

    @Transactional
    public UUID create(CreateTaskRequest request) {
        UUID  taskId = UUID.randomUUID();
        Instant now = Instant.now();

        TextCorrectionTaskEntity task = new TextCorrectionTaskEntity(
                taskId,
                TaskLanguage.fromString(request.language()),
                TaskStatus.NEW,
                request.text(),
                null,
                null,
                now,
                now
        );
        repository.save(task);
        return taskId;
    }

    @Transactional(readOnly = true)
    public TaskStatusResponse getTaskStatusResponse(UUID id) {
        TextCorrectionTaskEntity task = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task with id: " + id + " not found"));

        return new TaskStatusResponse(
                task.getId(),
                task.getStatus(),
                task.getStatus() == TaskStatus.DONE ? task.getCorrectedText() : null,
                task.getStatus() == TaskStatus.ERROR ? task.getErrorMessage() : null
        );
    }
}

