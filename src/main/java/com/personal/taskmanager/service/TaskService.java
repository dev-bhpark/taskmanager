package com.personal.taskmanager.service;

// Using SQL repository
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.personal.taskmanager.dto.TaskResponse;
import com.personal.taskmanager.exception.InvalidPaginationException;
import com.personal.taskmanager.exception.TaskAccessDeniedException;
import com.personal.taskmanager.exception.TaskNotFoundException;
import com.personal.taskmanager.exception.UserNotFoundException;
import com.personal.taskmanager.model.Task;
import com.personal.taskmanager.model.User;
import com.personal.taskmanager.repository.TaskRepository;
import com.personal.taskmanager.repository.UserRepository;

@Service // identifies a service component
public class TaskService {

	// Data's
	private final TaskRepository repository;
	private final UserRepository userRepository;

	public TaskService(TaskRepository repository, UserRepository userRepository) {
		this.repository = repository;
		this.userRepository = userRepository;
	}

	@PreAuthorize("hasRole('ADMIN')")
	@Transactional(readOnly = true)
	public List<TaskResponse> getUnassignedTasks() {

		return this.repository.findByUserIsNullOrderByIdAsc()
				.stream()
				.map(TaskResponse::from)
				.toList();
	}

	@Transactional
	public TaskResponse createTask(
			String title,
			String description,
			String username) {

		// Retrieve the user
		User user = userRepository.findByUsername(username)
				.orElseThrow(() -> new UsernameNotFoundException("Bad credential"));

		// Constructor a new task
		Task task = new Task(title, description);

		// Assign the user to the task
		task.setUser(user);

		// Save the task
		Task savedTask = repository.save(task);

		return TaskResponse.from(savedTask);
	}

	@Transactional
	public void unassignTask(
			int taskId,
			String username) {

		// Retrieve the task
		Task task = findOwnedTaskOrThrow(taskId, username);

		task.setUser(null);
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
	public void assignTask(
			int taskId,
			int userId,
			Authentication authentication) {

		// Retrieve task
		Task task = findTaskOrThrow(taskId);

		// Retrieve task's current owner
		User currentOwner = task.getUser();

		// get authenticated username;
		String username = authentication.getName();

		// Determine whether the requester is an administrator
		boolean isAdmin = authentication.getAuthorities()
				.stream()
				.anyMatch(authority -> 
					authority.getAuthority().equals(("ROLE_ADMIN"))
				);

		// Unassigned tasks require administrator privileges
		if(currentOwner == null){
			if(!isAdmin){
				throw new TaskAccessDeniedException();
			}
		}else if (!currentOwner.getUsername().equals(username)){

			// Only the current owner can transfer an assigned task
			throw new TaskAccessDeniedException();
		}

		// Retrieve the destination user
		User destinationUser = userRepository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException(userId));

		// Transfer ownership
		task.setUser(destinationUser);
	}

	/*
	 * Retrieve a task using the repository
	 */
	@Transactional(readOnly = true)
	public TaskResponse getTaskById(int id, String username) {

		Task task = findOwnedTaskOrThrow(id, username);

		return TaskResponse.from(task);
	}

	/*
	 * Retrieve all tasks
	 */
	@Transactional(readOnly = true)
	public List<TaskResponse> getAllTasks(
			String title,
			Boolean completed,
			String username) {

		// Handle blank titles
		if (title != null && title.isBlank()) {
			title = null;
		}

		return this.repository.searchTasks(title, completed, username)
				.stream()
				.map(TaskResponse::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public Page<TaskResponse> getAllTasks(
			String title,
			Boolean completed,
			String userName,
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

		return this.repository.searchTasks(title, completed, userName, pageable).map(TaskResponse::from);
	}

	/*
	 * Delete Task
	 */
	@Transactional
	public void deleteTask(int id, String username) {

		Task task = findOwnedTaskOrThrow(id, username);

		repository.delete(task);
	}

	/*
	 * Mark an existing task as completed,
	 * returning false if missing
	 */
	@Transactional
	public void completeTask(int id, String username) {

		Task task = findOwnedTaskOrThrow(id, username);

		task.setCompleted(true);

	}

	private Task findOwnedTaskOrThrow(int id, String username) {
		// Retrieve task
		Task task = findTaskOrThrow(id);

		// Retrieve user
		User user = task.getUser();

		if (user == null || !user.getUsername().equals(username)) {
			throw new TaskAccessDeniedException();
		}
		return task;
	}

	@Transactional(readOnly = true)
	private Task findTaskOrThrow(int id) {
		return repository.findById(id)
				.orElseThrow(() -> new TaskNotFoundException(id));
	}
}
