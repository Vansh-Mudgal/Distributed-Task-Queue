package com.vansh.repository;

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
public class JobClaimRepository{
	
	@Autowired
	private JdbcTemplate jdbc;
	
	public Optional<Job> claimNextJob(String workerId){
		String sql = """ 
				UPDATE jobs SET
					status = 'RUNNING',
					locked_by = ?,
					locked_at = now(),
					attempt_count = attempt_count + 1
				WHERE id = (
					SELECT id FROM jobs WHERE 
						status = 'PENDING' AND scheduled_at <= now()
					ORDER BY priority DESC, created_at ASC
					LIMIT 1
					FOR UPDATE SKIP LOCKED
				)
				RETURNING 
					id, type, payload, priority, attempt_count, max_retries, status, scheduled_at, created_at, locked_by, error_message
				""";
		
		List<Job> result = jdbc.query(sql, mapper(), workerId);
		return result.stream().findFirst();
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
