package com.personal.taskmanager.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.security.access.AccessDeniedException;


import com.personal.taskmanager.exception.DuplicateEmailException;
import com.personal.taskmanager.exception.DuplicateUsernameException;
import com.personal.taskmanager.exception.UserNotFoundException;
import com.personal.taskmanager.model.User;
import com.personal.taskmanager.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class UserService {

	private final UserRepository repository;

	private final PasswordEncoder encoder;

	public UserService(UserRepository repository, PasswordEncoder encoder) {
		this.repository = repository;
		this.encoder = encoder;
	}

	@Transactional
	public User createUser(
			String username,
			String email,
			String password) {

		// Check duplicate username
		if (repository.existsByUsername(username)) {
			throw new DuplicateUsernameException(username);
		}

		// Check for duplicate email if provided
		if (email != null && repository.existsByEmail(email)) {
			throw new DuplicateEmailException(email);
		}

		// hash the password
		String hashedPassword = encoder.encode(password);

		return repository.save(new User(username, email, hashedPassword));

	}

	@Transactional
	public void deleteUser(int userId, String username) {

		User user = this.repository.findById(userId)
				.orElseThrow(() -> new UserNotFoundException(userId));

		if(!user.getUsername().equals(username)){
			throw new AccessDeniedException(
				"You can only delete your own account"
			);
		}


		this.repository.delete(user);

	}
}
