package com.personal.taskmanager.repository;

import com.personal.taskmanager.model.Task;

import org.springframework.stereotype.Repository;

//import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap; // Use this instead of hasmap because of the race condition
import java.util.List;
import java.util.ArrayList;
import java.util.function.BiFunction;

// Dependency Injection
@Repository // tells Spring that this class is a data access component that Spring should manage
public class TaskRepository{

	//private final HashMap<Integer, Task> tasks = new HashMap<>();
	private final ConcurrentHashMap<Integer, Task> tasks = new ConcurrentHashMap<>();
	/*
	 * Insert or replace a task and return it
	 * */
	public Task save(Task task){

		// replace if task is already in the hash map
		// insert if there isn't 
		tasks.put(task.getId(), task);

		// Then return the task
		return task;
	}

	/*
	 * Return the corresponding task or null
	 * */
	public Task findById(int id){
		return tasks.get(id);	
	}

	/*
	 * Return a list of all tasks
	 * */
	public List<Task> findAll(){
		return new ArrayList<>(tasks.values());
	}

	/*
	 * Return whether a task was removed
	 * */
	public boolean deleteById(int id){
		return tasks.remove(id) != null;
	}

	/*
	 * Check whether an ID exists
	 * */
	public boolean existsById(int id){
		return tasks.containsKey(id);
	}

	/*
	 * Lookup and update as a single atomic operation for a particular key
	 * */
	public boolean completeById(int id){

		// Accepts two arguments and returns a result
		BiFunction<Integer, Task, Task> complete = (key, task) -> {
			task.setCompleted(true);
			return task;
		};

		/*
		 * computeIfPresent() 
		 * 	- Do nothing if the value doesn't exist on map
		 * 	- Remove the value from map, if lambda function returns null
		 * 	- Modify the value otherwise.
		 * */
		Task result = tasks.computeIfPresent(id, complete);

		return result != null;

		/*
		 * The above method is equivalent with this one
		return tasks.computeIfPresent(id, (key, task) -> {
				task.setCompleted(true);
				return task
				}) != null;
		*/
	}

	/*
	 * Return the number of tasks
	 * */
	public int count(){
		return tasks.size();
	}
}
