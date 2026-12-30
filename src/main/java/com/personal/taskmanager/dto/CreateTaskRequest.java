/*
 *	DTO(Data Transfer Object)
 *		- It allows us to define the data exchanged between the client and server independently of our
 *		  internal model.
 *
 *	We create a new class here even though we have Task.java for user's task request. 
 *	The reason is because the user doesn't have to handle all the datas that Task.java holdes, which are
 *	"id", "title", "description", and "completed".
 *
 *	Therefore we create another class so that the user can only deal with "title" and "description".
 * */

package com.personal.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 * The "record" keyword generates the following automatically:
 * 		- Private final fields
 * 		- A constructor
 * 		- Accessor methods
 * 		- toString()
 * 		- equals()
 * 		- hashCode()
 * */
public record CreateTaskRequest(
		
		@NotBlank(message = "Title can not be blank")
		@Size(max=255, message = "Title cannot exceed 255 characters")
		String title, 

		@Size(max=1000, message = "Description cannot exceed 1000 characters")
		String description){

}
