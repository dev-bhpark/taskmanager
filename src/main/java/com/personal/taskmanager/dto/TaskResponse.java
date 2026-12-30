package com.personal.taskmanager.dto;

import com.personal.taskmanager.model.Task;
import com.personal.taskmanager.model.User;

public record TaskResponse(
		Integer id,
		String title,
		String description,
		boolean completed,
		Integer userId,
		String username) {
	public static TaskResponse from(Task task) {

		User user = task.getUser();

		return new TaskResponse(
				task.getId(),
				task.getTitle(),
				task.getDescription(),
				task.isCompleted(),
				user != null ? user.getId() : null,
				user != null ? user.getUsername() : null
		);
	}
}
