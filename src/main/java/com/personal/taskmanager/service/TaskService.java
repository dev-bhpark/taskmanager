package com.personal.taskmanager.service;

import com.personal.taskmanager.repository.TaskRepository;
import com.personal.taskmanager.model.Task;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger; // Used to resolve race condition for id!!

@Service // identifies a service component
public class TaskService{
	// Data's
	private final TaskRepository repository;
	private final AtomicInteger nextId = new AtomicInteger(1);
	
	public TaskService(TaskRepository repository){
		this.repository = repository;
	}

	/*
	 * Generate an ID, create and save a task
	 * */
	public Task createTask(String title, String description){
		return this.repository.save(new Task(nextId.getAndIncrement(), title, description));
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
