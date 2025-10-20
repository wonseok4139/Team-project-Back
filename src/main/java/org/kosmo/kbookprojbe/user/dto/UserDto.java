package org.kosmo.kbookprojbe.user.dto;

// UserDto.java
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "사용자 DTO")
public class UserDto {
	@Schema(description = "사용자 PK, 이메일", example = "user@example.com")
	private String userId;

	@Schema(description = "이메일", example = "user@example.com")
	private String email;

	// Password는 출력에서 제외되므로 writeOnly로 선언
	@Schema(description = "패스워드 (write only)", accessMode = Schema.AccessMode.WRITE_ONLY)
	private String password;

	@Schema(description = "이름")
	private String name;

	@Schema(description = "주소")
	private String address;

	@Schema(description = "상세주소")
	private String subAddress;

	@Schema(description = "핸드폰")
	private String phone;

	@Schema(description = "서비스 동의 여부")
	private boolean serviceAgreement;

	@Schema(description = "개인정보 동의 여부")
	private boolean privacyAgreement;

	@Schema(description = "권한 / 0: Master, 1: Admin, 2: 일반 회원")
	private Integer role;

	@Schema(description = "회원 생성일시", example = "2025-09-18T12:34:56")
	private LocalDateTime createdAt;

	@Schema(description = "회원 정보 수정일시", example = "2025-09-18T15:20:10")
	private LocalDateTime updatedAt;

	@Schema(description = "리프레시 토큰")
	private String refreshToken;

	@Schema(description = "리프레시 토큰 만료일시", example = "2025-09-25T12:34:56")
	private Date refreshTokenExpiresAt;

}







