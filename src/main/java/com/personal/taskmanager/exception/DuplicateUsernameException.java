package com.personal.taskmanager.exception;

public class DuplicateUsernameException extends RuntimeException{

	public DuplicateUsernameException(String username){
		super(username + " is already in the data table");
	}
}
