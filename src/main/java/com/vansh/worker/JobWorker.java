package com.vansh.worker;

import java.util.Optional;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.vansh.domain.Job;
import com.vansh.domain.JobHandler;
import com.vansh.repository.JobClaimRepository;
import com.vansh.repository.JobRepository;
import com.vansh.retry.RetryService;

@Component
public class JobWorker {
 
    public JobWorker(JobClaimRepository claimRepository, JobHandlerRegistry handlerRegistry, RetryService retryService,
			JobRepository jobRepository) {
		super();
		this.claimRepository = claimRepository;
		this.handlerRegistry = handlerRegistry;
		this.retryService = retryService;
		this.jobRepository = jobRepository;
	}

	private final JobClaimRepository claimRepository;
    private final JobHandlerRegistry handlerRegistry;
    private final RetryService retryService;
    private final JobRepository jobRepository;
    
    private static final Logger logger = LogManager.getLogger(JobWorker.class);
 
    private final String workerId = "worker-" + UUID.randomUUID().toString().substring(0, 8);
 
    @Scheduled(fixedDelay = 5000)
    public void pollAndExecute() {
    	drainQueue();
    }
    
    @Async("applicationTaskExecutor")
    public void onNotification() {
    	logger.debug("[{}] Notification received. Waking up background worker thread.", workerId);
        drainQueue();
    }
    
    private void drainQueue() {
    	Optional<Job> job;
        while ((job = claimRepository.claimNextJob(workerId)).isPresent()) {
            executeJob(job.get());
        }
    }
 
    private void executeJob(Job job) {
        try {
            JobHandler handler = handlerRegistry.getHandler(job.type());
            handler.handle(job);
            jobRepository.markDone(job.id());
            logger.info("[{}] Completed job {} (type={})", workerId, job.id(), job.type());
        } catch (Exception e) {
            logger.error("[{}] Failed job {} attempt {}/{}: {}",
                workerId, job.id(), job.attemptCount(), job.maxRetries(), e.getMessage());
            retryService.handleFailure(job, e);
        }
    }
}

