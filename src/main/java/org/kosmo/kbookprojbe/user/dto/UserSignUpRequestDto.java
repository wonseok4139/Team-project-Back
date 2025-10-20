package org.kosmo.kbookprojbe.user.dto;

// UserSignUpRequestDto.java
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "회원가입 요청 DTO")
public class UserSignUpRequestDto {

	@Schema(description = "이메일 (로그인 ID)", example = "user@example.com", maxLength = 100)
	@NotBlank(message = "이메일은 필수입니다.")
	@Email(message = "유효한 이메일을 입력하세요.")
	@Size(max = 100)
	private String userId;

	@Schema(description = "비밀번호 (8자 이상)", example = "Passw0rd", maxLength = 50)
	@NotBlank(message = "비밀번호는 필수입니다.")
	@Size(min = 8, max = 50, message = "비밀번호는 8자리 이상이어야 합니다.")
	private String password;

	@Schema(description = "이름 (한글 또는 영문)", example = "홍길동", maxLength = 20)
	@NotBlank(message = "이름은 필수입니다.")
	@Size(max = 20)
	@Pattern(regexp = "^[가-힣a-zA-Z]+$", message = "이름은 한글 또는 영문만 허용됩니다.")
	private String name;

	@Schema(description = "도로명 주소 (선택)", maxLength = 500)
	@Size(max = 500)
	private String address;

	@Schema(description = "도로명 주소 - 상세주소 (선택)", maxLength = 500)
	@Size(max = 500)
	private String subAddress;

	@Schema(description = "핸드폰 (숫자만, 하이픈 제외)", example = "01012345678", maxLength = 15)
	@Pattern(regexp = "^\\d{10,15}$", message = "핸드폰 번호 형식이 잘못되었습니다.")
	private String phone;

	@Schema(description = "서비스 이용 동의 (필수)")
	@AssertTrue(message = "서비스 이용 약관에 동의해야 합니다.")
	private boolean serviceAgreement;

	@Schema(description = "개인정보 이용 동의 (필수)")
	@AssertTrue(message = "개인정보 이용 약관에 동의해야 합니다.")
	private boolean privacyAgreement;

	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
}
