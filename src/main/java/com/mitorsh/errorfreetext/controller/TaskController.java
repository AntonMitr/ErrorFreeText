package com.mitorsh.errorfreetext.controller;

import com.mitorsh.errorfreetext.model.dto.CreateTaskRequest;
import com.mitorsh.errorfreetext.model.dto.CreateTaskResponse;
import com.mitorsh.errorfreetext.model.dto.TaskStatusResponse;
import com.mitorsh.errorfreetext.service.TextCorrectionTaskService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TextCorrectionTaskService taskService;

    @PostMapping
    public ResponseEntity<CreateTaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        UUID taskId = taskService.create(request);
        return ResponseEntity
                .created(URI.create("/tasks/" + taskId))
                .body(new CreateTaskResponse(taskId));
    }

    @GetMapping("/{id}")
    public TaskStatusResponse get(@PathVariable UUID id) {
        return taskService.getTaskStatusResponse(id);
    }
}

