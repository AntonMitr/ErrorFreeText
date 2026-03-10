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

    private final TextCorrectionTaskRepository repository;
    private final YandexSpellerClient spellerClient;
    private final boolean enabled;
    private final int batchSize;

    public TaskProcessingScheduler(
            TextCorrectionTaskRepository repository,
            YandexSpellerClient spellerClient,
            @Value("${app.scheduler.enabled:true}") boolean enabled,
            @Value("${app.scheduler.batch-size:5}") int batchSize
    ) {
        this.repository = repository;
        this.spellerClient = spellerClient;
        this.enabled = enabled;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${app.scheduler.fixed-delay}")
    @Transactional
    public void processNewTasks() {
        if (!enabled) {
            return;
        }
        List<TextCorrectionTaskEntity> tasks =
                repository.lockNextBatchByStatus(TaskStatus.NEW.name(), batchSize);
        if (tasks.isEmpty()) {
            return;
        }
        log.info("Processing {} text correction tasks", tasks.size());
        for (TextCorrectionTaskEntity task : tasks) {
            processSingleTask(task);
        }
    }

    private void processSingleTask(TextCorrectionTaskEntity task) {
        try {
            Instant now = Instant.now();
            task.setStatus(TaskStatus.IN_PROGRESS);
            task.setUpdatedAt(now);
            repository.save(task);

            String corrected = spellerClient.correctText(task.getOriginalText(), task.getLanguage());

            task.setCorrectedText(corrected);
            task.setStatus(TaskStatus.DONE);
            task.setUpdatedAt(Instant.now());
            repository.save(task);
        } catch (Exception ex) {
            log.error("Failed to process task {}", task.getId(), ex);
            task.setStatus(TaskStatus.ERROR);
            task.setErrorMessage(ex.getMessage());
            task.setUpdatedAt(Instant.now());
            repository.save(task);
        }
    }
}

