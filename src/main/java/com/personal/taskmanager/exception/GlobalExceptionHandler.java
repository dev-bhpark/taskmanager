package com.personal.taskmanager.exception;

import com.personal.taskmanager.dto.ErrorResponse;
import com.personal.taskmanager.dto.ValidationErrorResponse;

import org.springframework.http.HttpStatus;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.http.ResponseEntity;

import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.validation.FieldError;

import org.springframework.context.MessageSourceResolvable;

import jakarta.servlet.http.HttpServletRequest;

import java.time.Instant;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;

// Registers this class as a Spring-managed component that can provide exception handling across
// REST controllers
@RestControllerAdvice
public class GlobalExceptionHandler {

	// Associates the following method with our custom exception type
	@ExceptionHandler(InvalidPaginationException.class)
	public ResponseEntity<ErrorResponse> handleInvalidPagination(
			// Spring supplies the xception object that was thrown during request processing
			InvalidPaginationException e,
			HttpServletRequest request) {

		return buildErrorResponse(
				HttpStatus.BAD_REQUEST,
				e.getMessage(),
				request);
	}

	@ExceptionHandler({
			DuplicateUsernameException.class,
			DuplicateEmailException.class
	})
	public ResponseEntity<ErrorResponse> handleDuplicateUser(
			RuntimeException e,
			HttpServletRequest request) {
		return buildErrorResponse(
				HttpStatus.CONFLICT,
				e.getMessage(),
				request);
	}

	@ExceptionHandler({
			TaskNotFoundException.class,
			UserNotFoundException.class
	})
	public ResponseEntity<ErrorResponse> handleNotFound(
			RuntimeException e,
			HttpServletRequest request) {
		return buildErrorResponse(HttpStatus.NOT_FOUND, e.getMessage(), request);
	}

	@ExceptionHandler(HandlerMethodValidationException.class)
	public ResponseEntity<ValidationErrorResponse> handleMethodValidation(
			HandlerMethodValidationException e,
			HttpServletRequest request) {
		Map<String, List<String>> errors = new HashMap<>();

		List<ParameterValidationResult> results = e.getParameterValidationResults();

		for (ParameterValidationResult result : results) {
			String parameterName = result.getMethodParameter().getParameterName();

			for (MessageSourceResolvable error : result.getResolvableErrors()) {
				String message = error.getDefaultMessage();

				errors.computeIfAbsent(parameterName, k -> new ArrayList<>()).add(message);

			}
		}

		// Construct a ValidationErrorResponse Object
		// Return HTTP 400 with the response body
		return buildValidationErrorResponse(errors, request);
	}

	// @ExceptionHandler(TaskNotFoundException.class)
	// public ResponseEntity<ErrorResponse> handleTaskNotFound(
	// 		TaskNotFoundException e,
	// 		HttpServletRequest request) {

	// 	return buildErrorResponse(
	// 			HttpStatus.NOT_FOUND,
	// 			e.getMessage(),
	// 			request);

	// }

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ValidationErrorResponse> handleValidation(
			MethodArgumentNotValidException e,
			HttpServletRequest request) {
		// Create hash map
		Map<String, List<String>> errors = new HashMap<>();

		// Get the field errors
		List<FieldError> fieldErrors = e.getBindingResult().getFieldErrors();

		// Use enhanced for loop
		for (FieldError error : fieldErrors) {

			// retrieve the field name
			String field = error.getField();

			// retrieve the default validation message
			String message = error.getDefaultMessage();

			// Add the message
			errors.computeIfAbsent(field, k -> new ArrayList<>()).add(message);
		}
		// Construct a ValidationErrorResponse Object
		// Return HTTP 400 with the response body
		return buildValidationErrorResponse(errors, request);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> handleTypeMismatch(
			MethodArgumentTypeMismatchException e,
			HttpServletRequest request) {
		String name = e.getName();

		// Or we could use this wildcard generics
		// Class<?> requiredType = e.getRequiredType();

		String message;

		if (e.getRequiredType() == null) {
			message = "invalid value for parameter '" + name + "'.";
		} else {
			message = String.format(
					"Invalid value for parameter '%s'. Expected type: %s.",
					name,
					e.getRequiredType().getSimpleName());
		}

		return buildErrorResponse(
				HttpStatus.BAD_REQUEST,
				message,
				request);

	}

	private ResponseEntity<ErrorResponse> buildErrorResponse(
			HttpStatus status,
			String message,
			HttpServletRequest request) {
		// Construct an ErrorResponse object
		ErrorResponse error = new ErrorResponse(
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getRequestURI(),
				Instant.now());

		// Includes the exception's message in the HTTP response
		return ResponseEntity.status(status).body(error);
	}

	private ResponseEntity<ValidationErrorResponse> buildValidationErrorResponse(
			Map<String, List<String>> errors,
			HttpServletRequest request) {
		ValidationErrorResponse error = new ValidationErrorResponse(
				HttpStatus.BAD_REQUEST.value(),
				HttpStatus.BAD_REQUEST.getReasonPhrase(),
				"Validation failed",
				request.getRequestURI(),
				Instant.now(),
				errors);
		return ResponseEntity.badRequest().body(error);
	}
}
