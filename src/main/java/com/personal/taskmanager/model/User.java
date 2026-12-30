package com.personal.taskmanager.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(nullable = false, unique = true, length = 50)
	private String username;

	@Column(unique = true, length = 255)
	private String email;

	@OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
	private List<Task> tasks = new ArrayList<>();

	protected User() {

	}

	public User(String username, String email) {
		this.username = username;
		this.email = email;
	}

	// Getters
	public Integer getId() {
		return this.id;
	}

	public String getUsername() {
		return this.username;
	}

	public String getEmail() {
		return this.email;
	}

	public List<Task> getTasks() {
		return this.tasks;
	}

	// Setters
	public void addTask(Task task) {

		// Get previous user
		User previousUser = task.getUser();

		// Determine whether this task is alredy assigned to the user
		if (task.getUser() == this) {
			return;
		}

		if(previousUser != null){
			previousUser.getTasks().remove(task);
		}		

		// Update the inverse side
		this.tasks.add(task);
		// Update the owning side
		task.setUser(this);
	}

	public void removeTask(Task task){
		// Get previous user
		User previousUser = task.getUser();

		if(previousUser != this){
			return;
		}

		this.tasks.remove(task);
		task.setUser(null);
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public void setEmail(String email) {
		this.email = email;
	}
}
