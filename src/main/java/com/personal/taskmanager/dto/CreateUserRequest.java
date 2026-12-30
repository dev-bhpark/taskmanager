package com.personal.taskmanager.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username must not be null") 
        @Size(max = 50, message = "Username cannot exceed 50 characters") 
        String username,

        @Email(message = "Invalid email format") 
        @Size(max = 255, message = "Eamil cannot exceed 255 characters") 
        String email
) {
}