package org.kosmo.kbookprojbe.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.util.Date;

@Data
@Schema(description = "리프레시 토큰 요청 DTO")
public class RefreshTokenRequestDto {
	@Schema(description = "사용자 ID", example = "test2@exam.com")
	private String userId;

	@Schema(description = "리프레시 토큰")
	private String refreshToken;

	@Schema(description = "토큰 만료시간")
	private Date expiresAt;
}
