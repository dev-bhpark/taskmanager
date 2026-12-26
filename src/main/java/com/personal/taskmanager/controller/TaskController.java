package com.personal.taskmanager.controller;

import com.personal.taskmanager.model.Task;
import com.personal.taskmanager.service.TaskService;
import com.personal.taskmanager.dto.CreateTaskRequest;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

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

	// Retrieve all tasks
	@GetMapping
	public ResponseEntity<List<Task>> getAllTasks(){
	
		// Returning status as 200 eventhough the list is returning [].
		return ResponseEntity.ok(this.service.getAllTasks());
	}

	// Retrive speciic task
	@GetMapping("/{id}")
	public ResponseEntity<Task> getTaskById(@PathVariable("id") int id){

		/*
		 * Imperative programming
			// Validate the ID
			if(id <= 0){
				return ResponseEntity.badRequest().build();
			}

			// Retrieve Optional<Task> from TaskService
			Optional<Task> task = this.service.getTaskById(id);

			// Check whether the Optional is empty
			if(task.isEmpty()){
				return ResponseEntity.notFound().build();
			}

			// Else it will return the value
			return ResponseEntity.ok(task.get());
		*/

		/* Functional Programing
		 	- service.getTaskById(id) => checks whether it has a task
		 	- .map(task -> ResponseEntity.ok(task)) => convert Optional<Task> into 
		 		ResponseEntity<Task>. If data exists it will return "RepositoryEntity.ok(task)"
		 	- .orElse(ResponseEntity.notFound().build()) => if Optional is empty it will
		 		return 404 Error
			return service.getTaskById(id)
				.map(task -> ResponseEntity.ok(task))
				.orElse(ResponseEntity.notFound().build());
		*/

		/*
		 * Method references
		 *
		 * return service.getTaskById(id)
		 * 		.map(ResponseEntity::ok)
		 * 		.orElse(ResponseEntity.notFound().build());
		 */

		// Using Sprint's built-in implementation
		if(id <= 0){
			return ResponseEntity.badRequest().build();
		}

		return ResponseEntity.of(service.getTaskById(id));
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
