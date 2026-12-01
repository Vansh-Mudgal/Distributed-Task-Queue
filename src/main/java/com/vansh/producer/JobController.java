package com.vansh.producer;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.vansh.producer.dto.CreateJobRequest;
import com.vansh.producer.dto.JobResponse;
import com.vansh.repository.JobRepository;

@RestController
public class JobController {
	
	@Autowired
	private JobProducerService service;
	@Autowired
	private JobRepository repo;
	
	@PostMapping("newJob")
	@ResponseStatus(HttpStatus.ACCEPTED)
	public JobResponse createJob(@RequestBody CreateJobRequest request) {
		return service.enqueue(request);
	}
	
	@GetMapping("job/{id}")
	public JobResponse getJob(@PathVariable UUID id) {
		return repo.findById(id).map(job -> new JobResponse(job.id(), job.status().name(), job.createdAt()))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
	}
}
