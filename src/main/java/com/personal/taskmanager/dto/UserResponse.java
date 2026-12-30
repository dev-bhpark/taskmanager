package com.personal.taskmanager.dto;

import com.personal.taskmanager.model.User;

public record UserResponse(
    Integer id,
    String username,
    String email
){
    public static UserResponse from(User user){

        return new UserResponse(
            user.getId(), 
            user.getUsername(), 
            user.getEmail()
        );
    }
}