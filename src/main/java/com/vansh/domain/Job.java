package com.vansh.domain;

import java.time.Instant;
import java.util.UUID;

public record Job(
		UUID id,
		String type,
		String payload,
		int priority,
		int attemptCount,
		int maxRetries,
		JobStatus status,
		Instant scheduledAt,
		Instant createdAt,
		String lockedBy,
		String errorMessage
) {}
