package com.personal.taskmanager.model;

/*
 *  This class defines data structures
 * */
public class Task{
	
	// Four private instance variables from the table
	private final int id;
	private String title;
	private String description;
	private boolean completed;


	// A constructor accepting all four attributes.
	public Task(int id, String title, String description, boolean completed){
		this.id = id;
		this.title = title;
		this.description = description;
		this.completed = completed;
	}
	// A constructor accepting 'id', 'title', and 'description', defaulting 'completed' to 'false'
	public Task(int id, String title, String description){
		this(id, title, description, false);
	}

	// Getters for all four attributes.
	public int getId(){
		return this.id;
	}

	public String getTitle(){
		return this.title;
	}

	public String getDescription(){
		return this.description;
	}

	public boolean isCompleted(){
		return this.completed;
	}

	// Setters for 'title', 'description, and 'completed'.
	public void setTitle(String title){
		this.title = title;
	}

	public void setDescription(String description){
		this.description = description;
	}

	public void setCompleted(boolean completed){
		this.completed = completed;
	}
}
