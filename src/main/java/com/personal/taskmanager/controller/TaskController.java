package com.personal.taskmanager.controller;

import com.personal.taskmanager.service.UserService;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.personal.taskmanager.dto.CreateTaskRequest;
import com.personal.taskmanager.dto.TaskResponse;
import com.personal.taskmanager.model.Task;
import com.personal.taskmanager.service.TaskService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

// tells Srping that this class handles HTTP requests and writes its handler methods' return values directly into HTTP response bodies.
@RestController
// defines which HTTP requests should be directed to a controller or handler
// method.
@RequestMapping("/tasks")
public class TaskController {

	private final UserService userService;
    private final TaskService service;

	public TaskController(TaskService service, UserService userService) {
		this.service = service;
        this.userService = userService;
	}

	// Retrive speciic task
	@GetMapping("/{id}")
	public ResponseEntity<TaskResponse> getTaskById(
			@PathVariable("id") 
			@Positive(message = "Task ID must be positive")
			int id
	){

		// Retrieve TaskResposne through TaskService
		// Rturn HTTP 200 with the response body
		return ResponseEntity.ok(this.service.getTaskById(id));
	}

	// Retrieve all tasks
	@GetMapping
	public ResponseEntity<List<Task>> getAllTasks(
			@RequestParam(name = "title", required = false) String title,
			@RequestParam(name = "completed", required = false) Boolean completed) {

		return ResponseEntity.ok(service.getAllTasks(title, completed));

	}

	@GetMapping("/paged")
	public ResponseEntity<PagedModel<TaskResponse>> getPagedTasks(
			@RequestParam(name = "title", required = false)
			String title,

			@RequestParam(name = "completed", required = false)
			Boolean completed,

			@RequestParam(name = "page", defaultValue = "0")
			@PositiveOrZero(message = "Page must be greather than or equal to zero")
			int page,

			@RequestParam(name = "size", defaultValue = "2")
			@Min(value = 1, message = "Page size must be at least 1")
			@Max(value = 100, message = "Page size cannot exceed 100")
			int size

	){

		Page<TaskResponse> tasks = service.getAllTasks(title, completed, page, size);

		PagedModel<TaskResponse> response = new PagedModel<>(tasks);

		return ResponseEntity.ok(response);
	}

	@PostMapping // Handles HTTP POST requests
	// @RequestBody = Converts the HTTP request body into a Java object
	public ResponseEntity<Task> createTask(
			@Valid @RequestBody CreateTaskRequest request) {

		// Create a task through TaskService
		Task task = this.service.createTask(request.title(), request.description());

		// Return the created task with HTTP 201
		return ResponseEntity.status(HttpStatus.CREATED).body(task);
	}

	// Used to partially modify an existing resources
	@PatchMapping("/{id}/complete")
	public ResponseEntity<Void> completeTask(
			@PathVariable("id") 
			@Positive(message = "Task ID must be positive")
			int id
	){
		// Make complete true
		this.service.completeTask(id);

		// Return HTTP 204
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/{taskId}/unassign")
	public ResponseEntity<Void> unassignTask(
		@PathVariable("taskId")
		@Positive(message = "Task ID must be positive")
		int taskId
	){
		this.service.unassignTask(taskId);

		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/{taskId}/assign/{userId}")
	public ResponseEntity<Void> assignTask(
		@PathVariable("taskId")
		@Positive(message = "Task ID must be positive")
		int taskId,
		@PathVariable("userId")
		@Positive(message = "User ID must be positive")
		int userId
	){
		this.service.assignTask(taskId, userId);

		return ResponseEntity.noContent().build();

	}


	@DeleteMapping("/{id}")
	// Void -> reference type representing the absence of a response body.
	public ResponseEntity<Void> deleteTask(
			@PathVariable("id") 
			@Positive(message = "Task ID must be positive")
			int id
	){
		this.service.deleteTask(id);

		return ResponseEntity.noContent().build();
	}

}
