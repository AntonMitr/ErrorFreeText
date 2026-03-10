package com.mitorsh.errorfreetext.service;

import com.mitorsh.errorfreetext.model.TaskStatus;
import com.mitorsh.errorfreetext.model.TextCorrectionTaskEntity;
import com.mitorsh.errorfreetext.speller.YandexSpellerClient;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class TaskProcessingScheduler {

    private static final Logger log = LoggerFactory.getLogger(TaskProcessingScheduler.class);

    private final TextCorrectionTaskRepository taskRepository;
    private final YandexSpellerClient spellerClient;
    private final int batchSize;

    public TaskProcessingScheduler(
            TextCorrectionTaskRepository taskRepository,
            YandexSpellerClient spellerClient,
            @Value("${app.scheduler.batch-size:5}") int batchSize
    ) {
        this.taskRepository = taskRepository;
        this.spellerClient = spellerClient;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.fixed-delay}")
    @Transactional
    public void processNewTasks() {
        List<TextCorrectionTaskEntity> newTasks =
                taskRepository.findByStatus(TaskStatus.NEW.name(), batchSize);
        if (newTasks.isEmpty()) {
            return;
        }
        log.info("Processing {} text correction tasks", newTasks.size());
        for (TextCorrectionTaskEntity task : newTasks) {
            processSingleTask(task);
        }
    }

    private void processSingleTask(TextCorrectionTaskEntity task) {
        try {
            String corrected = spellerClient.correctText(task.getOriginalText(), task.getLanguage());

            task.setCorrectedText(corrected);
            task.setStatus(TaskStatus.DONE);
            task.setUpdatedAt(Instant.now());
            taskRepository.save(task);

            log.info("Task {} processed successfully", task.getId());
        } catch (Exception ex) {
            log.error("Failed to process task {}", task.getId(), ex);
            task.setStatus(TaskStatus.ERROR);
            task.setErrorMessage(ex.getMessage());
            task.setUpdatedAt(Instant.now());
            taskRepository.save(task);
        }
    }
}

