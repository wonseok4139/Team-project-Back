package org.kosmo.kbookprojbe.common.util;

// JwtTokenResponseDto.java
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "JWT 토큰 응답 DTO")
public class JwtTokenResponseDto {
	@Schema(description = "액세스 토큰")
	private String accessToken;

	@Schema(description = "리프레시 토큰")
	private String refreshToken;

	@Schema(description = "만료(초)")
	private Long expiresIn;

	@Schema(description = "토큰 타입")
	private String tokenType;

	@Schema(description = "사용자 이메일")
	private String email;

	@Schema(description = "사용자 이메일")
	private String userId;

	@Schema(description = "사용자 이름")
	private String name;
}
