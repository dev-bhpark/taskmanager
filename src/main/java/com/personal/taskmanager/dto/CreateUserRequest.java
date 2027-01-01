package com.personal.taskmanager.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Username must not be null") 
        @Size(max = 50, message = "Username cannot exceed 50 characters") 
        String username,

        @Email(message = "Invalid email format") 
        @Size(max = 255, message = "Eamil cannot exceed 255 characters") 
        String email,


        @NotBlank(message="Password must not be null")
        @Size(min = 15, message = "Password must be at least 15 characters")
        String password
) {
        @AssertTrue(message = "Password cannot exceed 72 UTF-8 bytes")
        public boolean isPasswordLengthValid(){
                return password == null ||
                        password.getBytes(StandardCharsets.UTF_8).length <= 72;
        }

}