package com.personal.taskmanager.exception;

public class TaskAccessDeniedException extends RuntimeException{
    public TaskAccessDeniedException(){
        super("You do not have permission to access this task");
    }
}