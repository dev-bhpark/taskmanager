package com.personal.taskmanager.exception;

import com.personal.taskmanager.dto.ErrorResponse;

import java.time.Instant;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;

import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.ResponseEntity;

// Registers this class as a Spring-managed component that can provide exception handling across
// REST controllers
@RestControllerAdvice
public class GlobalExceptionHandler{

	// Associates the following method with our custom exception type
	@ExceptionHandler(InvalidPaginationException.class)
	public ResponseEntity<ErrorResponse> handleInvalidPagination(
			// Spring supplies the xception object that was thrown during request processing
			InvalidPaginationException e,
			HttpServletRequest request
	){

		return buildErrorResponse(
				HttpStatus.BAD_REQUEST,
				e.getMessage(),
				request
		);
	}

	@ExceptionHandler(TaskNotFoundException.class)
	public ResponseEntity<ErrorResponse>handleTaskNotFound(
			TaskNotFoundException e,
			HttpServletRequest request){

		return buildErrorResponse(
				HttpStatus.NOT_FOUND,
				e.getMessage(),
				request
		);

	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ErrorResponse> handleTypeMismatch(
			MethodArgumentTypeMismatchException e,
			HttpServletRequest request
	){
		String name = e.getName();

		// Or we could use this wildcard generics
		// Class<?> requiredType = e.getRequiredType();

		String message;

		if(e.getRequiredType() == null){
			message = "invalid value for parameter '" + name + "'.";
		}else{
			message = String.format(
					"Invalid value for parameter '%s'. Expected type: %s.",
					name,
					e.getRequiredType().getSimpleName()
			);
		}

		return buildErrorResponse(
			HttpStatus.BAD_REQUEST,
			message,
			request
		);
		
	}

	private ResponseEntity<ErrorResponse> buildErrorResponse(
			HttpStatus status,
			String message,
			HttpServletRequest request
	){
		// Construct an ErrorResponse object
		ErrorResponse error = new ErrorResponse(
			status.value(),
			status.getReasonPhrase(),
			message,
			request.getRequestURI(),
			Instant.now()
		);

		// Includes the exception's message in the HTTP response
		return ResponseEntity.status(status).body(error);
	}
}
