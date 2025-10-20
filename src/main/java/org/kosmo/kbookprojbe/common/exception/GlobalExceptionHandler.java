package org.kosmo.kbookprojbe.common.exception;

// GlobalExceptionHandler.java

import org.kosmo.kbookprojbe.common.ApiResponse;
import org.kosmo.kbookprojbe.common.exception.ErrorCode;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex) {
		String msg = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> e.getField() + ": " + e.getDefaultMessage())
				.collect(Collectors.joining(", "));
		log.warn("Validation failed: {}", msg);
		return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getStatus())
				.body(ApiResponse.error(ErrorCode.VALIDATION_ERROR.getCode(), msg));
	}

	@ExceptionHandler(BindException.class)
	public ResponseEntity<ApiResponse<Object>> handleBind(BindException ex) {
		String msg = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> e.getField() + ": " + e.getDefaultMessage())
				.collect(Collectors.joining(", "));
		return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getStatus())
				.body(ApiResponse.error(ErrorCode.VALIDATION_ERROR.getCode(), msg));
	}

	@ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
	public ResponseEntity<ApiResponse<Object>> handleAuth(RuntimeException ex) {
		log.warn("Authentication error: {}", ex.getMessage());
		return ResponseEntity.status(ErrorCode.AUTHENTICATION_FAILED.getStatus())
				.body(ApiResponse.error(ErrorCode.AUTHENTICATION_FAILED.getCode(),
						"존재하지 않는 이메일이거나 비밀번호가 틀렸습니다."));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ApiResponse<Object>> handleIllegalArg(IllegalArgumentException ex) {
		return ResponseEntity.status(ErrorCode.BAD_REQUEST.getStatus())
				.body(ApiResponse.error(ErrorCode.BAD_REQUEST.getCode(), ex.getMessage()));
	}

	@ExceptionHandler(ConstraintViolationException.class)
	public ResponseEntity<ApiResponse<Object>> handleConstraint(ConstraintViolationException ex) {
		return ResponseEntity.status(ErrorCode.VALIDATION_ERROR.getStatus())
				.body(ApiResponse.error(ErrorCode.VALIDATION_ERROR.getCode(), ex.getMessage()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Object>> handleAll(Exception ex) {
		log.error("Unexpected error", ex);
		return ResponseEntity.status(ErrorCode.INTERNAL_SERVER_ERROR.getStatus())
				.body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "서버 내부 오류가 발생했습니다."));
	}
}
