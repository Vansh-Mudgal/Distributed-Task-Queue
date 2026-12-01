package com.vansh.scheduler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.vansh.notify.PgNotifyPublisher;

@Component
public class DelayedJobScheduler {

	@Autowired
    private JdbcTemplate jdbc;
	@Autowired
    private PgNotifyPublisher notifyPublisher;
 
    @Scheduled(fixedDelay = 1000)
    public void promoteDelayedJobs() {
        Integer count = jdbc.queryForObject("""
            SELECT COUNT(*) FROM jobs
            WHERE status = 'PENDING' AND scheduled_at <= now()
            """, Integer.class);
 
        if (count != null && count > 0) {
            notifyPublisher.notify("new_job", "delayed_jobs_ready");
        }
    }

	
}
