package org.kosmo.kbookprojbe.common.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {
	VALIDATION_ERROR("VALIDATION_ERROR", HttpStatus.BAD_REQUEST),
	AUTHENTICATION_FAILED("AUTHENTICATION_FAILED", HttpStatus.UNAUTHORIZED),
	ACCESS_DENIED("ACCESS_DENIED", HttpStatus.FORBIDDEN),
	RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND),
	CONFLICT("CONFLICT", HttpStatus.CONFLICT),
	INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", HttpStatus.INTERNAL_SERVER_ERROR),
	BAD_REQUEST("BAD_REQUEST", HttpStatus.BAD_REQUEST);

	private final String code;
	private final HttpStatus status;

	ErrorCode(String code, HttpStatus status) {
		this.code = code;
		this.status = status;
	}
	public String getCode() { return code; }
	public HttpStatus getStatus() { return status; }
}
