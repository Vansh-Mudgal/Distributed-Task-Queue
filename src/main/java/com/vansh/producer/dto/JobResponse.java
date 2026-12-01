package com.vansh.producer.dto;

import java.time.Instant;
import java.util.UUID;

public record JobResponse(
		UUID jobId,
		String status,
		Instant createdAt
){}
