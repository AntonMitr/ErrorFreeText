package com.mitorsh.errorfreetext.service;

import com.mitorsh.errorfreetext.model.TextCorrectionTaskEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TextCorrectionTaskRepository extends JpaRepository<TextCorrectionTaskEntity, UUID> {

    @Query(
            value = """
                    select *
                    from text_correction_tasks
                    where status = :status
                    order by created_at
                    for update skip locked
                    limit :limit
                    """,
            nativeQuery = true
    )
    List<TextCorrectionTaskEntity> lockNextBatchByStatus(@Param("status") String status, @Param("limit") int limit);
}

