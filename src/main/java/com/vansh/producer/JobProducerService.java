package com.vansh.producer;

import java.time.Instant;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.vansh.domain.Job;
import com.vansh.domain.JobStatus;
import com.vansh.notify.PgNotifyPublisher;
import com.vansh.producer.dto.CreateJobRequest;
import com.vansh.producer.dto.JobResponse;
import com.vansh.repository.JobRepository;

import tools.jackson.databind.ObjectMapper;

@Service
@Transactional
public class JobProducerService {
	
	private final ObjectMapper mapper = new ObjectMapper();
	@Autowired
	private JobRepository jobRepo;
	@Autowired
	private PgNotifyPublisher notifyPublisher;
	
	public JobResponse enqueue(CreateJobRequest request) {
		Job job = new Job(
				UUID.randomUUID(),
				request.type(),
				mapper.writeValueAsString(request.payload()),
				request.priority(),
				0,
				request.maxRetries() > 0 ? request.maxRetries() : 3,
				JobStatus.PENDING,
				Instant.now(),
				Instant.now(),
				null,
				null
				);
		jobRepo.insert(job);
        notifyPublisher.notify("new_job", job.id().toString()); // wake workers
		return new JobResponse(job.id(),"PENDING", job.createdAt());
	}
	

	public JobResponse enqueueRaw(String type, String jsonPayload) {
	    Job job = new Job(
	        UUID.randomUUID(),
	        type,
	        jsonPayload,           
	        0,                     
	        0,                     
	        3,                     
	        JobStatus.PENDING,
	        Instant.now(),
	        Instant.now(),
	        null, null
	    );

	    jobRepo.insert(job);
	    notifyPublisher.notify("new_job", job.id().toString());
	    return new JobResponse(job.id(), "PENDING", job.createdAt());
	}
	
}
