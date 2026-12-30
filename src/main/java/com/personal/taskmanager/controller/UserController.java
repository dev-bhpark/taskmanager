package com.personal.taskmanager.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.personal.taskmanager.dto.UserResponse;
import com.personal.taskmanager.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.personal.taskmanager.dto.CreateUserRequest;
import com.personal.taskmanager.model.User;


@RestController
@RequestMapping("/users")
public class UserController{

    private final UserService service;

    public UserController(UserService service){
        this.service = service;
    }

    @PostMapping    
    public ResponseEntity<UserResponse> createUser(
        @Valid 
        @RequestBody CreateUserRequest request
    ){
        User user = this.service.createUser(request.username(), request.email());

        UserResponse response = UserResponse.from(user);

        // Return the created user with HTTP 201
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @DeleteMapping("/{userId}")
	public ResponseEntity<Void> deleteUser(
		@PathVariable("userId")
		@Positive(message = "User ID must be positive")
		int userId
	){
		this.service.deleteUser(userId);

		return ResponseEntity.noContent().build();
	}
}