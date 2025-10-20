package org.kosmo.kbookprojbe.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Schema(description = "표준 API 응답")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
	@Schema(description = "요청 성공 여부")
	private boolean success;

	@Schema(description = "메시지")
	private String message;

	@Schema(description = "실제 데이터")
	private T data;

	@Schema(description = "에러 코드(실패 시)")
	private String errorCode;

	// 성공 응답
	public static <T> ApiResponse<T> success(T data, String message) {
		return new ApiResponse<>(true, message, data, null);
	}

	public static <T> ApiResponse<T> success(T data) {
		return success(data, "OK");
	}

	// 실패 응답
	public static <T> ApiResponse<T> error(String errorCode, String message) {
		return new ApiResponse<>(false, message, null, errorCode);
	}
}
