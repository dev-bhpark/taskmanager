package com.personal.taskmanager.repository;

import com.personal.taskmanager.model.Task;

import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Value;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.List;
import java.util.ArrayList;

@Repository
public class JdbcTaskRepository {

	private final String url;
	private final String username;
	private final String password;

	// @Value: allows Spring to inject configuration values into managed objects
	/*
	 * When Spring Boot starts, it performs the following operations
	 * 1. Load 'application.properties'
	 * 2. Registers configuration values in the Spring Environment
	 * 3. Discovers JdbcTaskRepository through @Repository
	 * 4. Resolves each @Value placeholder
	 * 5. Calls the constructor with the resolved values
	 */
	public JdbcTaskRepository(
			@Value("${app.database.url}") String url,
			@Value("${app.database.username}") String username,
			@Value("${app.database.password}") String password) {
		this.url = url;
		this.username = username;
		this.password = password;

	}

	private Connection getConnection() throws SQLException{
		return DriverManager.getConnection(
			url, username, password
		);
	}

	public Task findById(int id) {
		// 1. Declare a parameterized SQL query
		String sql = """ 
			SELECT * FROM tasks
			WHERE id = ?
			""";
		// 2. Establish connection using getConnection()
		try(
			Connection connection = getConnection();
			// Create a PreparedStatement
			PreparedStatement statement = connection.prepareStatement(sql);
		){
			// 3. Bind the ID parameter
			statement.setInt(1, id);	

			// 4. Execute the query
			try(ResultSet result = statement.executeQuery()){
				// 5. Check whether a row exists
				if(result.next()){
					// 6. Return mapRow(result) if found
					return mapRow(result);
				}
				// 7. Return null if missing 
				return null;
			}

			// 8. Handle SQLException
		}catch(SQLException e){
			/*
			 	Here we throw an exception. It is because in TaskController.java if 
			 	the task is received as null, then it will give an 404 Error. Thus,
			 	if we return null here then the user will believe that the task doesn't
				exists, but actually it is a connection error.
			*/
			throw new IllegalStateException(
				"Failed to retrieve task with ID " + id ,e
			);
		}
	}

	public List<Task> findAll(){
		// 1. Retrieve all four task attributes from PostgreSQL
		// 2. Sort tasks by ID in ascending order
		String sql = """
			SELECT *
			FROM tasks
			ORDER BY id ASC;
			""";
		// 3. Create an ArrayList<Task>
		List<Task> tasks = new ArrayList<>();
		
		// 4. Use try-with-resources
		try(
			Connection connection = getConnection();
			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet result = statement.executeQuery();
		){
			// 5. Traverse the entire ResultSet
			while(result.next()){
				// 6. Reuse mapRow()
				tasks.add(mapRow(result));

			}

			// 7. Return an empty list if no tasks exist
			return tasks;

		// 8. Wrap any SQLException in an IllegalStateException
		}catch(SQLException e){
			throw new IllegalStateException(
				"Failed to retrieve tasks in SQL", e
			);

		}
	}

	public Task save(String title, String description){
		// 1. Declare a parameterized INSERT statement
		// 2. Allow PostgreSQL to generate the ID.
		// 3. Allow PostgreSQL to supply the default completion status.
		// 4. Use RETURNING to retrieve all four task attributes
		String sql = """
			INSERT INTO tasks(title, description)
			VALUES(?, ?)
			RETURNING *;
		""";
		// 5. Establish a connection using getConnection()
		try(
			Connection connection = getConnection();
			PreparedStatement statement = connection.prepareStatement(sql);
		){
		
			// 6. Bind both parameters
			statement.setString(1, title);
			statement.setString(2, description);
			
			// 7. Execute the appropriate JDBC execution method
			try(ResultSet result = statement.executeQuery()){
				if(result.next()){
					// 8. Reuse mapRow()
					return mapRow(result);
				}

				// Without this exception handler the method will silently throw null
				throw new IllegalStateException(
					"Task insertion returned no row"
				);
			}


		// 10. Wrap any SQLEception, preserving its original cause.
		}catch(SQLException e){
			// 9. Throw and IllegalStateException if the insertion unexpectedly returns no row
			throw new IllegalStateException(
				"Failed to insert tasks in SQL", e
			);
		}
	}

	public boolean deleteById(int id){
		// Use a parameterized DELETE statement.
		String sql = """
			DELETE FROM tasks
			WHERE id = ?
			""";

		String errorMessage = "Failed to delete task with ID: " + id;
		return executeUpdateById(sql, id, errorMessage);	
	}

	public boolean completeById(int id){
		// Use a parameterized UPDATE statement
		// Set completed to TRUE.
		String sql = """
			UPDATE tasks
			SET completed = TRUE
			WHERE id = ?
			""";
		String errorMessage = "Failed to update task with ID: " + id;
		return executeUpdateById(sql, id, errorMessage);

	}

	private boolean executeUpdateById(String sql, int id, String errorMessage){
		try(
			Connection connection = getConnection();
			PreparedStatement statement = connection.prepareStatement(sql);
		){
			// Set id to the parameter
			statement.setInt(1, id);
			// Return whether the task exists and was updated
			// Return true even if the task was already completed
			return statement.executeUpdate() > 0;

		}catch(SQLException e){
			throw new IllegalStateException(
				errorMessage, e
			);
		}
	}

	public boolean existsById(int id){
		String sql = """
			SELECT EXISTS(
				SELECT 1
				FROM tasks
				WHERE id = ?
			) AS task_exists;

			""";
			try(
				Connection connection = getConnection();
				PreparedStatement statement = connection.prepareStatement(sql);
			){

				statement.setInt(1, id);

				try(ResultSet result = statement.executeQuery()){
					if(result.next()){
						// return the statement of the value that was returned
						return result.getBoolean("task_exists");

					}
					throw new IllegalStateException(
						"EXISTS query returned no row"
					);
				}

			}catch(SQLException e){
				throw new IllegalStateException(
					"Failed to check existence of task with ID " + id, e
				);
			}
	}

	public long count(){
		String sql = """
			SELECT COUNT(*) AS total_tasks
			FROM tasks
			""";
		try(
			Connection connection = getConnection();
			PreparedStatement statement = connection.prepareStatement(sql);
			ResultSet result = statement.executeQuery();
		){
			if(result.next()){
				return result.getLong("total_tasks");
			}
			
			throw new IllegalStateException(
				"COUNT query returned no row"
			);

		}catch(SQLException e){
			throw new IllegalStateException(
				"Failed to count tasks", e
			);
		}

	}

	// Implementing Row Mapping so that it will return a value that the
	// "result" is pointing at.
	private Task mapRow(ResultSet result) throws SQLException {

		return new Task(
				result.getInt("id"),
				result.getString("title"),
				result.getString("description"),
				result.getBoolean("completed"));

	}
}
