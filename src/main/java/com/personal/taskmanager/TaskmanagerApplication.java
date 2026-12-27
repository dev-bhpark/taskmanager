package com.personal.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.aop.support.AopUtils;
import org.springframework.dao.DataAccessException;

import com.personal.taskmanager.service.TaskService;
import com.personal.taskmanager.repository.JdbcTaskRepository;
import com.personal.taskmanager.repository.TaskRepository;


import java.util.List;
import java.util.ArrayList;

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
	public CommandLineRunner testJpaRepository(TaskRepository repository){
		return args -> { 
			System.out.println("==== Repository Experiment ====");

			System.out.println(
				"Declared type: " +
				TaskRepository.class.getName()
			);

			System.out.println(
				"Runtime type: " +
				repository.getClass().getName()
			);

			System.out.println(
				"Is interface: " +
				TaskRepository.class.isInterface()
			);

			System.out.println(
				"Is AOP proxy: " +
				AopUtils.isAopProxy(repository)
			);

			System.out.println(
				"Target class: " +
				AopUtils.getTargetClass(repository).getName()
			);

			System.out.println(
				"Total tasks: " +
				repository.count()
			);
			System.out.println("=============================");
		};
	}
}
