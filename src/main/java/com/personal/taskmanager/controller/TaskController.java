package com.personal.taskmanager.controller;

import com.personal.taskmanager.model.Task;
import com.personal.taskmanager.service.TaskService;
import com.personal.taskmanager.dto.CreateTaskRequest;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.web.PagedModel;

import java.util.List;

// tells Srping that this class handles HTTP requests and writes its handler methods' return values directly into HTTP response bodies.
@RestController 
// defines which HTTP requests should be directed to a controller or handler method.
@RequestMapping("/tasks")
public class TaskController{

	private final TaskService service;

	public TaskController(TaskService service){
		this.service = service;
	}

	// Retrive speciic task
	@GetMapping("/{id}")
	public ResponseEntity<Task> getTaskById(@PathVariable("id") int id){

		// Using Sprint's built-in implementation
		if(id <= 0){
			return ResponseEntity.badRequest().build();
		}

		return ResponseEntity.ok(service.getTaskById(id));
	}

	// Retrieve all tasks
	@GetMapping
	public ResponseEntity<List<Task>> getAllTasks(
			@RequestParam(name = "title", required = false) 
			String title,
			@RequestParam(name = "completed", required = false)
			Boolean completed
	){

		return ResponseEntity.ok(service.getAllTasks(title, completed));

	}

	@GetMapping("/paged")
	public ResponseEntity<PagedModel<Task>> getPagedTasks(
			@RequestParam(name = "title", required = false)
			String title,
			@RequestParam(name = "completed", required = false)
			Boolean completed,
			@RequestParam(name = "page", defaultValue = "0")
			int page,
			@RequestParam(name = "size", defaultValue = "2")
			int size

	){

		Page<Task> tasks = service.getAllTasks(title, completed, page, size);

		PagedModel<Task> response = new PagedModel<>(tasks);

		return ResponseEntity.ok(response);
	}

	@PostMapping // Handles HTTP POST requests
	// @RequestBody = Converts the HTTP request body into a Java object
	public ResponseEntity<Task> createTask(
			@Valid
			@RequestBody CreateTaskRequest request
	){

		// Create a task through TaskService
		Task task = this.service.createTask(request.title(), request.description());

		// Return the created task with HTTP 201
		return ResponseEntity.status(HttpStatus.CREATED).body(task);
	}

	// Used to partially modify an existing resources
	@PatchMapping("/{id}/complete")
	public ResponseEntity<Void> completeTask(
			@PathVariable("id") int id
	){
		// If the input id is or or negative number return bad request
		if(id <= 0){
			return ResponseEntity.badRequest().build();
		}

		// Make complete true
		this.service.completeTask(id);

		// Return HTTP 204
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/{id}")
	// Void -> reference type representing the absence of a response body.
	public ResponseEntity<Void> deleteTask(@PathVariable("id") int id){
		
		if(id <= 0){
			return ResponseEntity.badRequest().build();
		}

		this.service.deleteTask(id);

		return ResponseEntity.noContent().build();
	}
}
