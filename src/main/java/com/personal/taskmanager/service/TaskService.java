package com.personal.taskmanager.service;

// Using SQL repository
import com.personal.taskmanager.repository.TaskRepository;
import com.personal.taskmanager.model.Task;
import com.personal.taskmanager.exception.InvalidPaginationException;
import com.personal.taskmanager.exception.TaskNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
	public Task getTaskById(int id){

		return this.repository.findById(id)
			.orElseThrow(()-> new TaskNotFoundException(id));
	}

	/*
	 * Retrieve all tasks
	 * */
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
			throw new InvalidPaginationException(
				"Page cannot be negative"
			);
		}

		if(size < 1 || size > 100){
			throw new InvalidPaginationException(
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
	public void deleteTask(int id){

		Task task = this.getTaskById(id);

		repository.delete(task);
	}

	/*
	 * Mark an existing task as completed,
	 * returning false if missing
	 * */
	@Transactional
	public void completeTask(int id){

		Task task = this.getTaskById(id);

		task.setCompleted(true);
	}
}
