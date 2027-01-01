package com.personal.taskmanager;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 * Architecture of the In-Memory CRUD REST API
 *
 * CRUD : Create, Read, Update, Delete
 * REST : Representational State Transfer
 * API  : Application Programming Interface
 *
 * 1. Client (curl)
 *    - Sends HTTP requests to the server.
 *    - Provides JSON request bodies when necessary.
 *    - Receives HTTP responses and status codes.
 *
 * 2. TaskController (Presentation Layer)
 *    - Handles incoming HTTP requests.
 *    - Validates request parameters and request bodies.
 *    - Delegates operations to TaskService.
 *    - Constructs HTTP responses.
 *
 *    a. GET /tasks
 *       - Retrieves all tasks.
 *
 *    b. GET /tasks/{id}
 *       - Retrieves a specific task by ID.
 *
 *    c. POST /tasks
 *       - Creates a new task from the request body.
 *
 *    d. PATCH /tasks/{id}/complete
 *       - Marks an existing task as completed.
 *
 *    e. DELETE /tasks/{id}
 *       - Deletes an existing task by ID.
 *
 * 3. TaskService (Business Logic Layer)
 *    - Implements application business logic.
 *    - Generates task IDs using AtomicInteger.
 *    - Creates Task objects.
 *    - Delegates storage operations to TaskRepository.
 *
 * 4. TaskRepository (Data Access Layer)
 *    - Manages in-memory storage using ConcurrentHashMap.
 *    - Uses Integer as the key and Task as the value.
 *    - Performs insertion, retrieval, update, and deletion.
 *
 * 5. Task (Model)
 *    - Represents an individual task.
 *    - Contains id, title, description, and completed.
 *
 * 6. CreateTaskRequest (DTO)
 *    - Represents incoming task creation data.
 *    - Contains title and description.
 *
 * Note:
 *    All task data is stored in memory and is lost
 *    when the application terminates.
 */

@SpringBootApplication
public class TaskmanagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TaskmanagerApplication.class, args);
	}

	@Bean
	public CommandLineRunner testPasswordEncoder() {
		return args -> {
			PasswordEncoder encoder = new BCryptPasswordEncoder();
			String password = "Hello123!";

			// Encode the password
			String firstEncryption = encoder.encode(password);

			// Encode the SAME password again
			String secondEncryption = encoder.encode(firstEncryption);

			System.out.println("First Hash: " + firstEncryption);
			System.out.println("Second Hasn: " + secondEncryption);

			// Compare the two hashes
			System.out.println("Comparing two encriptions: " + firstEncryption.equals(secondEncryption));

			// Verify original password agains the first hash
			System.out.println("Verifying password using fisrt hash: " + encoder.matches(password, firstEncryption));

			// Verify "WrongPassword" against the first has
			System.out.println("Verifying passowrd called \"WrongPassword\" to first hash: " +  encoder.matches("WrongPassword", firstEncryption));

		};
	}

}
