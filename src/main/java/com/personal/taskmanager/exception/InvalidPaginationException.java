package com.personal.taskmanager.exception;

public class InvalidPaginationException extends RuntimeException{
	public InvalidPaginationException(String message){
		super(message);
	}
}
