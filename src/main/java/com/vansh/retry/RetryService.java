package com.vansh.retry;

import java.time.Instant;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vansh.domain.Job;
import com.vansh.repository.JobRepository;

@Service
public class RetryService {

	private static final Logger logger = LogManager.getLogger(RetryService.class);
	@Autowired
    private JobRepository jobRepository;
	@Autowired
    private  DeadLetterService deadLetterService;

    public void handleFailure(Job job, Exception cause) {
        if (job.attemptCount() < job.maxRetries()) {
        	
            long delaySeconds = (long) Math.pow(2, job.attemptCount());
            Instant retryAt = Instant.now().plusSeconds(delaySeconds);
 
            jobRepository.reschedule(job.id(), retryAt);
            logger.info("Scheduled retry for job {} in {}s (attempt {}/{})",
                job.id(), delaySeconds, job.attemptCount(), job.maxRetries());
 
        } else {
            deadLetterService.archive(job, cause.getMessage());
            jobRepository.markFailed(job.id(), cause.getMessage());
            logger.error("Job {} permanently failed after {} attempts", job.id(), job.attemptCount());
        }
    }

	
}
