package com.personal.taskmanager.repository;

import com.personal.taskmanager.model.Task;

import org.springframework.stereotype.Repository;

// Importing class for JdbcTemplate
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.List;

// Importing this for Optaion
import java.util.Optional;

@Repository
public class JdbcTaskRepository {

	// Declaring a jdbcTemplate where it controlls
	// Connections, exception, and resource cleanup automatically
	private final JdbcTemplate jdbcTemplate;

	public JdbcTaskRepository(JdbcTemplate jdbcTemplate){
		this.jdbcTemplate = jdbcTemplate;
	}

	public Optional<Task> findById(int id){

		// Declaring SQL
		String sql = """
			SELECT id, title, description, completed
			FROM tasks
			WHERE id = ?
			""";
	
		// Executing jdbcTemplate.query();
		List<Task> tasks = jdbcTemplate.query(sql, this::mapRow, id);

		// If the list is empty, return an empty Optional
		// Otherwise wrap the first task inside an Optional and return it
		return tasks.isEmpty() ? Optional.empty() : Optional.of(tasks.getFirst());
	}

	public List<Task> findAll() {

		// Declaring SQL to retrieve all four attributes
		// Sorting it by ID in ascending order
		String sql = """
				SELECT id, title, description, completed
				FROM tasks
				ORDER BY id ASC;
				""";
		
		// Use jdbcTemplate.query()
		// Reuser your existing mapRow() method
		return jdbcTemplate.query(sql, this::mapRow);
	}

	// Save method is modified to handle multiple save option with one Connection is made
	public Task save(String title, String description) {
	
		// Declare a parameterized INSERT statement
		// RETURNING to retrieve all four attributes
		String sql = """
			INSERT INTO tasks(title, description)
			VALUES(?, ?)
			RETURNING id, title, description, completed
			""";
		
		// Execute jdbcTemplate.queryForObject()
		// Supply a RowMapper using existing mapRow
		// Bind title and description through varargs
		// Return the newly created Task
		return jdbcTemplate.queryForObject(sql, this::mapRow, title, description);
	}
	
	public boolean deleteById(int id) {
		// Use a parameterized DELETE statement.
		String sql = """
				DELETE FROM tasks
				WHERE id = ?
				""";
		
		return  jdbcTemplate.update(sql, id) > 0 ;
	}

	public boolean completeById(int id) {
		// Use a parameterized UPDATE statement
		// Set completed to TRUE.
		String sql = """
				UPDATE tasks
				SET completed = TRUE
				WHERE id = ?
				""";

		return jdbcTemplate.update(sql, id) > 0;
	}

	public boolean updateTitle(int id, String title){
		String sql = """
			UPDATE tasks
			SET title = ?
			Where id = ?
			""";

		return jdbcTemplate.update(sql, title,id) > 0;

	}

	public boolean existsById(int id) {
		String sql = """
				SELECT EXISTS(
					SELECT 1
					FROM tasks
					WHERE id = ?
				) AS task_exists;

				""";

		return jdbcTemplate.queryForObject(
				sql,
				Boolean.class,
				id
		);
	}

	public long count() {
		String sql = """
				SELECT COUNT(*) AS total_tasks
				FROM tasks
				""";
		return jdbcTemplate.queryForObject(
				sql,
				Long.class

		);
	}

	// Implementing Row Mapping so that it will return a value that the
	// "result" is pointing at.
	private Task mapRow(ResultSet result, int rowNum) throws SQLException {

		return new Task(
				result.getInt("id"),
				result.getString("title"),
				result.getString("description"),
				result.getBoolean("completed"));

	}
}
