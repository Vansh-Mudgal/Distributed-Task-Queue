package com.vansh.retry;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.vansh.domain.Job;
import com.vansh.producer.JobProducerService;

@Repository
 class DeadLetterService {

	@Autowired
	private JdbcTemplate jdbc;
	
    public void archive(Job job, String errorMessage) {
        jdbc.update("""
            INSERT INTO dead_letter_jobs
              (original_job_id, type, payload, error_message, attempt_count)
            VALUES (?, ?, ?::jsonb, ?, ?)
            """,
            job.id(), job.type(), job.payload(), errorMessage, job.attemptCount()
        );
    }
    
    public void replay(UUID deadLetterJobId, JobProducerService producer) {
        jdbc.query("SELECT * FROM dead_letter_jobs WHERE id = ?",
            (rs, _) -> {
                producer.enqueueRaw(rs.getString("type"), rs.getString("payload"));
                return null;
            }, deadLetterJobId);
    }

	
}
