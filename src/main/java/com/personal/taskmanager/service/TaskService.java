package com.personal.taskmanager.service;

// Using SQL repository
import com.personal.taskmanager.repository.JdbcTaskRepository;

import com.personal.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger; // Used to resolve race condition for id!!

@Service // identifies a service component
public class TaskService{
	// Data's
	// Replacing existing TaskRepository dependency with JdbcTaskRepository
	private final JdbcTaskRepository repository;

	// 3. Modify constructor injection accordinly
	public TaskService(JdbcTaskRepository repository){
		this.repository = repository;
	}

	// 5. Modify createTask() to use our new save(String title, Stirng description)method
	public Task createTask(String title, String description){
		return repository.save(title, description);
	}

	/*
	 * Retrieve a task using the repository
	 * */
	public Task getTaskById(int id){
		return this.repository.findById(id);
	}
	/*
	 * Retrieve all tasks
	 * */
	public List<Task> getAllTasks(){
		return this.repository.findAll();
	}

	/*
	 * Delete Task
	 * */
	public boolean deleteTask(int id){
		return this.repository.deleteById(id);
	}

	/*
	 * Mark an existing task as completed,
	 * returning false if missing
	 * */
	public boolean completeTask(int id){
		return repository.completeById(id);
	}
}
