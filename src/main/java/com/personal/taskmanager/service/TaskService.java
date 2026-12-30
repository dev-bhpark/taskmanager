package com.personal.taskmanager.service;

// Using SQL repository
import com.personal.taskmanager.repository.TaskRepository;
import com.personal.taskmanager.repository.UserRepository;
import com.personal.taskmanager.model.Task;
import com.personal.taskmanager.model.User;
import com.personal.taskmanager.dto.TaskResponse;
import com.personal.taskmanager.exception.InvalidPaginationException;
import com.personal.taskmanager.exception.TaskNotFoundException;
import com.personal.taskmanager.exception.UserNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import java.util.Optional;

@Service // identifies a service component
public class TaskService {

	// Data's
	private final TaskRepository repository;
	private final UserRepository userRepository;

	public TaskService(TaskRepository repository, UserRepository userRepository) {
		this.repository = repository;
		this.userRepository = userRepository;
	}

	public TaskResponse createTask(String title, String description) {

		Task task = new Task(title, description);

		Task savedTask = repository.save(task);

		return TaskResponse.from(savedTask);
	}

	@Transactional
	public void unassignTask(int taskId) {

		Task task = findTaskOrThrow(taskId);

		User user = task.getUser();

		if (user == null){
			return;
		}

		user.removeTask(task);
	}

	@Transactional
	public List<Task> createTaskPair(
			String title1,
			String description1,
			String title2,
			String description2) {

		Task task1 = repository.save(new Task(title1, description1));
		Task task2 = repository.save(new Task(title2, description2));

		return List.of(task1, task2);
	}

	@Transactional
	public TaskResponse assignTask(int taskId, int userId) {

		// Retrieve task
		Task task = findTaskOrThrow(taskId);

		// Retrieve user
		User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));

		// Assign the user to task
		task.setUser(user);

		return TaskResponse.from(task);

	}

	/*
	 * Retrieve a task using the repository
	 */
	@Transactional(readOnly = true)
	public TaskResponse getTaskById(int id) {

		Task task = repository.findByIdWithUser(id).orElseThrow(() -> new TaskNotFoundException(id));

		return TaskResponse.from(task);
	}

	/*
	 * Retrieve all tasks
	 */
	public List<TaskResponse> getAllTasks(String title, Boolean completed) {

		if (title != null && title.isBlank()) {
			title = null;
		}

		return this.repository.searchTasks(title, completed)
				.stream()
				.map(TaskResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public Page<TaskResponse> getAllTasks(
			String title,
			Boolean completed,
			int page,
			int size) {

		if (page < 0) {
			throw new InvalidPaginationException(
					"Page cannot be negative");
		}

		if (size < 1 || size > 100) {
			throw new InvalidPaginationException(
					"Page size must be between 1 and 100");
		}

		// If the title is blank make it null
		if (title != null && title.isBlank()) {
			title = null;
		}

		Pageable pageable = PageRequest.of(page, size);

		return this.repository.searchTasks(title, completed, pageable).map(TaskResponse::from);
	}

	/*
	 * Delete Task
	 */
	@Transactional
	public TaskResponse deleteTask(int id) {

		Task task = findTaskOrThrow(id);

		TaskResponse response = TaskResponse.from(task);

		repository.delete(task);

		return response;
	}

	/*
	 * Mark an existing task as completed,
	 * returning false if missing
	 */
	@Transactional
	public TaskResponse completeTask(int id) {

		Task task = findTaskOrThrow(id);

		return TaskResponse.from(task);
	}

	@Transactional(readOnly = true)
	private Task findTaskOrThrow(int id) {
		return repository.findById(id)
				.orElseThrow(() -> new TaskNotFoundException(id));
	}
}
