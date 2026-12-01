package com.vansh.repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.vansh.domain.Job;
import com.vansh.domain.JobStatus;

@Repository
public class JobRepository{
	
	@Autowired
	private JdbcTemplate jdbc;
	
	public void insert(Job job) {
		jdbc.update("""
				INSERT INTO jobs (id, type, payload, priority, status, max_retries, scheduled_at, created_at)
				VALUES (?, ?, ?::jsonb, ?, 'PENDING', ?, ?, ?)
				""",
				job.id(), job.type(), job.payload(), job.priority(), job.maxRetries(), Timestamp.from(job.scheduledAt()), Timestamp.from(job.createdAt()));
	}
	
    public void markDone(UUID jobId) {
        jdbc.update("""
            UPDATE jobs SET status = 'DONE', completed_at = now() WHERE id = ?
            """, jobId);
    }
    
    public void markFailed(UUID jobId, String errorMessage) {
        jdbc.update("""
            UPDATE jobs SET status = 'FAILED', error_message = ? WHERE id = ?
            """, errorMessage, jobId);
    }
    
    public void reschedule(UUID jobId, Instant scheduledAt) {
        jdbc.update("""
            UPDATE jobs
            SET status = 'PENDING', scheduled_at = ?, locked_by = null, locked_at = null
            WHERE id = ?
            """, Timestamp.from(scheduledAt), jobId);
    }

    public Optional<Job> findById(UUID jobId) {
        List<Job> results = jdbc.query(
            "SELECT * FROM jobs WHERE id = ?", mapper(), jobId);
        return results.stream().findFirst();
    }

    private RowMapper<Job> mapper(){
		return (rs, _) -> new Job(
				rs.getObject("id", UUID.class),
				rs.getString("type"),
	            rs.getString("payload"),
	            rs.getInt("priority"),
	            rs.getInt("attempt_count"),
	            rs.getInt("max_retries"),
	            JobStatus.valueOf(rs.getString("status")),
	            rs.getTimestamp("scheduled_at").toInstant(),
	            rs.getTimestamp("created_at").toInstant(),
	            rs.getString("locked_by"),
	            rs.getString("error_message")
				); 
	}
    
}
