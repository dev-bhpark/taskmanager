package com.personal.taskmanager.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record ValidationErrorResponse(
		int status,
		String error,
		String message,
		String path,
		Instant timestamp,
		Map<String, List<String>> errors
){}
