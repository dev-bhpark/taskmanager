package com.personal.taskmanager.exception;

public class UserNotFoundException extends RuntimeException{
	public UserNotFoundException(int id){
		super("User was not found with the ID of " + id);
	}
}
