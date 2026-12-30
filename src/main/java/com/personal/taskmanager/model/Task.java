package com.personal.taskmanager.model;

import jakarta.persistence.*;

@Entity // declares that a Java class represents a persistent entity managed through JPA
@Table(name = "tasks") // explicitly specifies which database table corresponds to our entity
public class Task{

	// FetchType.Lazy = Requests that hibername defer loading the associated user's data until needed.
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "user_id") // sepcifies the foreign key column that represents this relationship
	private User user;

	@Id // Identifies the primary key of the entity
	// @GeneratedValue: Indicates that the identifier should be generated Automatically
	// GenerationType.IDENTITY: Specifies that the database generates the identifier through an identity column
	@GeneratedValue(strategy = GenerationType.IDENTITY) 
	private Integer id;

	// @Column: configures the mapping between an instance variable and a database column
	// @Column(name = "title", nullable = false, length = 255) 
	// name can be omitted when the field and column name are identical
	@Column(nullable = false, length = 255)
	private String title;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(nullable = false)
	private boolean completed;

	// Hibernate's non-argument constructor
	protected Task(){

	}

	// Constructor for creating new tasks
	public Task(String title, String description){
		this.title = title;
		this.description = description;
		this.completed = false;
	}

	// Constructor to handle JDBC implementation
	public Task(int id, String title, String description, boolean completed){
		this.id = id;
		this.title = title;
		this.description = description;
		this.completed = completed;
	}
	

	// Getters 
	public Integer getId(){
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

	public User getUser(){
		return this.user;
	}

	// Setters 
	public void setTitle(String title){
		this.title = title;
	}

	public void setDescription(String description){
		this.description = description;
	}

	public void setCompleted(boolean completed){
		this.completed = completed;
	}

	public void setUser(User user){
		this.user = user;
	}
}
