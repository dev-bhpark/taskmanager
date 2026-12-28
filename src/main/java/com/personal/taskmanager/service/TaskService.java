package com.personal.taskmanager.service;

// Using SQL repository
import com.personal.taskmanager.repository.TaskRepository;
import com.personal.taskmanager.model.Task;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import java.util.Optional;

@Service // identifies a service component
public class TaskService{

	// Data's
	private final TaskRepository repository;

	public TaskService(TaskRepository repository){
		this.repository = repository;
	}

	public Task createTask(String title, String description){
		return repository.save(new Task(title, description));
	}

	@Transactional
	public List<Task> createTaskPair(
			String title1,
			String description1,
			String title2,
			String description2){

		Task task1 = repository.save(new Task(title1, description1));
		Task task2 = repository.save(new Task(title2, description2));

		return List.of(task1, task2);
	}

	/*
	 * Retrieve a task using the repository
	 * */
	public Optional<Task> getTaskById(int id){
		return this.repository.findById(id);
	}

	/*
	 * Retrieve all tasks
	 * */
// 	public List<Task> getAllTasks(Boolean completed){
// 
// 		// If there are no completed in the query it will find all the tasks
// 		// based on the id
// 		if(completed == null){
// 			return this.repository.findAll(Sort.by("id").ascending());
// 		}
// 	
// 		// Else it will find the value with the specific completed value with
// 		// id being in order of ascending
// 		return this.repository.findByCompletedOrderByIdAsc(completed);
// 	}

	public List<Task> getAllTasks(String title, Boolean completed){
		if(title != null && title.isBlank()){
			title = null;
		}

		return this.repository.searchTasks(title, completed);
		
	}

	public Page<Task> getAllTasks(
			String title, 
			Boolean completed,
			int page,
			int size
	){
		if(page < 0){
			throw new IllegalArgumentException(
				"Page cannot be negative"
			);
		}

		if(size < 1 || size > 100){
			throw new IllegalArgumentException(
				"Page size must be between 1 and 100"
			);
		}

		// If the title is blank make it null
		if(title != null && title.isBlank()){
			title = null;
		}

		Pageable pageable = PageRequest.of(page, size);

		return this.repository.searchTasks(title, completed, pageable);
	}

	/*
	 * Delete Task
	 * */
	@Transactional
	public boolean deleteTask(int id){

		// Retrieve an Optional<Task> 
		Optional<Task> task = repository.findById(id);
		
		if(task.isEmpty()){
			return false;
		}
	
		// After getting the data, delete from the SQL
		repository.delete(task.get());

		return true;
	}

	/*
	 * Mark an existing task as completed,
	 * returning false if missing
	 * */
	@Transactional
	public boolean completeTask(int id){

		// Retrieve an Optional<Task> using findById()
		Optional<Task> task = repository.findById(id);

		if(task.isEmpty()){
			return false;
		}

		task.get().setCompleted(true);

		return true;
	}
}
