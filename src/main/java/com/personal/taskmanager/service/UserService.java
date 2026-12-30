package com.personal.taskmanager.service;

import org.springframework.stereotype.Service;

import com.personal.taskmanager.exception.DuplicateEmailException;
import com.personal.taskmanager.exception.DuplicateUsernameException;
import com.personal.taskmanager.exception.UserNotFoundException;
import com.personal.taskmanager.model.User;
import com.personal.taskmanager.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {

	private final UserRepository repository;

	public UserService(UserRepository repository) {
		this.repository = repository;
	}

	@Transactional
	public User createUser(String username, String email) {

		if (repository.existsByUsername(username)) {
			throw new DuplicateUsernameException(username);
		}

		if (email != null && repository.existsByEmail(email)) {
			throw new DuplicateEmailException(email);
		}

		return repository.save(new User(username, email));

	}
	@Transactional
	public void deleteUser(int userId){
		User user = this.repository.findById(userId)
			.orElseThrow(() -> new UserNotFoundException(userId));

		this.repository.delete(user);

	}
}
