package com.vansh.producer.dto;

public record CreateJobRequest(
		String type,
		Object payload,
		int priority,
		int maxRetries
){}
