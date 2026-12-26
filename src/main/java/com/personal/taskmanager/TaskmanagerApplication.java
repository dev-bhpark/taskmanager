package com.personal.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.aop.support.AopUtils;
import org.springframework.dao.DataAccessException;

import com.personal.taskmanager.service.TaskService;
import com.personal.taskmanager.repository.JdbcTaskRepository;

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
/*
	@Bean
	CommandLineRunner testTransaction(JdbcTaskRepository repository){
		return args ->{
			System.out.println("Before: " + repository.count());
			try{
				repository.savePair(
					"Transaction Test A",
					"First insertion",
					"Transaction Test B",
					"Second insertion"
				);
			}catch(IllegalStateException e){
				System.out.println(e.getMessage());
			}
			System.out.println("After: " + repository.count());
			
		};

	}
*/

	/*
	@Bean
	public CommandLineRunner testConnectionPool(
			JdbcTaskRepository repository){
		return args -> {

			List<Thread> workers = new ArrayList<>();
		
			long start = System.nanoTime();

			for(int i = 0; i < 10; i++){

				// Create a Thread using a lambda expression
				Thread worker = new Thread (() ->{
					// Retrieve the PostgreSql PID
					int pid = repository.getBackendPid();

					// Retrieve current Java thread name
					String name = Thread.currentThread().getName();

					System.out.printf(
						"Thread: %s | PostgreSQL PID: %d%n",
						name, pid
					);
				});

				// Add the thread to workers
				workers.add(worker);				

				// Start the thread
				worker.start();
				
			}

			// Use an enhance for loop to join every worker
			for(Thread work : workers){
				work.join();
			}

			long end = System.nanoTime();

			double elapsed = (end - start) / 1_000_000_000.0;

			// Print a completion message
			System.out.printf(
				"All workers finished in %.3f seconds%n",
				elapsed
			);

		};
	}
	*/

	/*@Bean
	public CommandLineRunner testProxy(
			TaskService service, JdbcTaskRepository repository
	){
		return args ->{

			long before = repository.count();

			System.out.println("Before: " + before);

			try{
				service.createTaskPair(
					"Transaction Test Java",
					"First insertion",
					"",
					"Invalid second insertion"
				);
			}catch(DataAccessException e){
				System.out.println(
					"Exception: " + e.getClass().getSimpleName()
				);
			}

			long after = repository.count();

			System.out.println("After: " + after);

			System.out.println(
				"Rollback successful: " + (before == after)
			);
		};
	}
	*/
}
