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
        var id = UUID.randomUUID();
        var now = Instant.now();

        var entity = new TextCorrectionTaskEntity(
                id,
                TaskLanguage.fromString(request.language()),
                TaskStatus.NEW,
                request.text(),
                null,
                null,
                now,
                now
        );
        repository.save(entity);
        return id;
    }

    @Transactional(readOnly = true)
    public TaskStatusResponse get(UUID id) {
        var entity = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Task with id: " + id + " not found"));

        return new TaskStatusResponse(
                entity.getId(),
                entity.getStatus(),
                entity.getStatus() == TaskStatus.DONE ? entity.getCorrectedText() : null,
                entity.getStatus() == TaskStatus.ERROR ? entity.getErrorMessage() : null
        );
    }
}

