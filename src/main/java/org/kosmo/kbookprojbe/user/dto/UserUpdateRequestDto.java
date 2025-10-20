package org.kosmo.kbookprojbe.user.dto;

// UserUpdateRequestDto.java
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "회원정보 수정 DTO")
public class UserUpdateRequestDto {

	@Schema(description = "아이디 / 이메일", example = "user@example.com", maxLength = 100)
	@Size(max = 100)
	private String userId;

	@Schema(description = "이름 (필수)")
	@Size(max = 20)
	@Pattern(regexp = "^[가-힣a-zA-Z]+$", message = "이름은 한글 또는 영문만 허용됩니다.")
	private String name;

	@Schema(description = "이메일 (메일 발송용, 선택)", example = "user@example.com", maxLength = 100)
	@Email
	@Size(max = 100)
	private String email;

	@Schema(description = "새 비밀번호 (필수, 8자 이상)", example = "NewPassw0rd")
	@Size(min = 8, max = 50, message = "비밀번호는 8자 이상이어야 합니다.")
	private String password;

	@Schema(description = "주소 (선택)")
	@Size(max = 500)
	private String address;

	@Schema(description = "상세주소 (선택)")
	@Size(max = 500)
	private String subAddress;

	@Schema(description = "핸드폰 (선택)")
	@Pattern(regexp = "^\\d{10,15}$", message = "핸드폰 번호 형식이 잘못되었습니다.")
	private String phone;
}
