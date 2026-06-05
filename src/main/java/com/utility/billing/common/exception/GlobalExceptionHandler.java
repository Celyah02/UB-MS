package com.utility.billing.common.exception;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

/** Maps application and security exceptions to consistent JSON error responses. */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(BadRequestException.class)
	ResponseEntity<ApiError> handleBadRequest(BadRequestException ex, HttpServletRequest request) {
		return buildResponse(HttpStatus.BAD_REQUEST, List.of(ex.getMessage()), request.getRequestURI());
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	ResponseEntity<ApiError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
		return buildResponse(HttpStatus.NOT_FOUND, List.of(ex.getMessage()), request.getRequestURI());
	}

	@ExceptionHandler(BadCredentialsException.class)
	ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex, HttpServletRequest request) {
		return buildResponse(HttpStatus.UNAUTHORIZED, List.of("Invalid email or password"), request.getRequestURI());
	}

	@ExceptionHandler(DisabledException.class)
	ResponseEntity<ApiError> handleDisabled(DisabledException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.FORBIDDEN,
				List.of("Account is not activated. Please verify your OTP."),
				request.getRequestURI());
	}

	@ExceptionHandler(AuthenticationException.class)
	ResponseEntity<ApiError> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
		return buildResponse(HttpStatus.UNAUTHORIZED, List.of("Please login to access this resource"), request.getRequestURI());
	}

	@ExceptionHandler(AccessDeniedException.class)
	ResponseEntity<ApiError> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.FORBIDDEN,
				List.of("You do not have permission to perform this action"),
				request.getRequestURI());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.CONFLICT,
				List.of("The request could not be completed due to a data integrity conflict (e.g. duplicate or invalid value)."),
				request.getRequestURI());
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
		List<String> messages = ex.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.toList();
		return buildResponse(HttpStatus.BAD_REQUEST, messages, request.getRequestURI());
	}

	@ExceptionHandler(HttpRequestMethodNotSupportedException.class)
	ResponseEntity<ApiError> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.METHOD_NOT_ALLOWED,
				List.of("This action is not supported for the requested URL"),
				request.getRequestURI());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				List.of("Malformed or unreadable request body"),
				request.getRequestURI());
	}

	@ExceptionHandler(MissingServletRequestParameterException.class)
	ResponseEntity<ApiError> handleMissingParam(MissingServletRequestParameterException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				List.of("Missing required request parameter: " + ex.getParameterName()),
				request.getRequestURI());
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.BAD_REQUEST,
				List.of("Invalid value for parameter: " + ex.getName()),
				request.getRequestURI());
	}

	@ExceptionHandler(NoResourceFoundException.class)
	ResponseEntity<ApiError> handleNoResource(NoResourceFoundException ex, HttpServletRequest request) {
		return buildResponse(
				HttpStatus.NOT_FOUND,
				List.of("The requested resource was not found"),
				request.getRequestURI());
	}

	/**
	 * Last-resort handler for any otherwise-unmapped exception. Logs the full
	 * stack trace for diagnosis and returns a consistent JSON 500 instead of
	 * leaking a stack trace or default error page to the client.
	 */
	@ExceptionHandler(Exception.class)
	ResponseEntity<ApiError> handleUnexpected(Exception ex, HttpServletRequest request) {
		LOGGER.error("Unhandled exception on {} {}", request.getMethod(), request.getRequestURI(), ex);
		return buildResponse(
				HttpStatus.INTERNAL_SERVER_ERROR,
				List.of("An unexpected error occurred. Please try again later."),
				request.getRequestURI());
	}

	private ResponseEntity<ApiError> buildResponse(HttpStatus status, List<String> messages, String path) {
		ApiError error = ApiError.of(status.value(), status.getReasonPhrase(), messages, path);
		return ResponseEntity.status(status).body(error);
	}
}
