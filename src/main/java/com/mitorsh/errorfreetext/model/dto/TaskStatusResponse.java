package com.mitorsh.errorfreetext.model.dto;

import com.mitorsh.errorfreetext.model.TaskStatus;

import java.util.UUID;

public record TaskStatusResponse(
        UUID taskId,
        TaskStatus status,
        String correctedText,
        String errorMessage
) {
}

