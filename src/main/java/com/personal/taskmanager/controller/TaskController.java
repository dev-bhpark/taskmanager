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

		return ResponseEntity.of(service.getTaskById(id));
	}

	// Retrieve all tasks
// 	@GetMapping
// 	public ResponseEntity<List<Task>> getAllTasks(
// 			@RequestParam(name = "completed", required = false)
// 			Boolean completed
// 	){
// 		return ResponseEntity.ok(service.getAllTasks(completed));
// 	}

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
		try{

			Page<Task> tasks = service.getAllTasks(title, completed, page, size);

			PagedModel<Task> response = new PagedModel<>(tasks);

			return ResponseEntity.ok(response);

		} catch(IllegalArgumentException e){

			return ResponseEntity.badRequest().build();

		}
	}

	@PostMapping // Handles HTTP POST requests
	// @RequestBody = Converts the HTTP request body into a Java object
	public ResponseEntity<Task> createTask(@RequestBody CreateTaskRequest request){
		// Validate the tile
		// Considering the null condition first because if the value is null and if it
		// tries to check whether it is blank it will throw null point exception.
		if(request.title() == null || request.title().isBlank()){
			return ResponseEntity.badRequest().build();
		}

		// Create a task through TaskService
		Task task = this.service.createTask(request.title(), request.description());

		// Return the created task with HTTP 201
		return ResponseEntity.status(HttpStatus.CREATED).body(task);
	}

	// Used to partially modify an existing resources
	@PatchMapping("/{id}/complete")
	public ResponseEntity<Void> completeTask(@PathVariable("id") int id){
		// If the input id is or or negative number return bad request
		if(id <= 0){
			return ResponseEntity.badRequest().build();
		}

		// Make that task completed
		if(service.completeTask(id)){
			return ResponseEntity.noContent().build();
		}else{
			return ResponseEntity.notFound().build();
		}


	}

	@DeleteMapping("/{id}")
	// Void -> reference type representing the absence of a response body.
	public ResponseEntity<Void> deleteTask(@PathVariable("id") int id){
		
		if(id <= 0){
			return ResponseEntity.badRequest().build();
		}

		if(service.deleteTask(id)){
			return ResponseEntity.noContent().build();
		}else{
			return ResponseEntity.notFound().build();
		}
	}
}
