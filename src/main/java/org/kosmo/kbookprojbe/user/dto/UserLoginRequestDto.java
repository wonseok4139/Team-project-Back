package org.kosmo.kbookprojbe.user.dto;

// UserLoginRequestDto.java
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "로그인 요청 DTO")
public class UserLoginRequestDto {
	@Schema(description = "이메일", example = "user@example.com")
	@NotBlank(message = "이메일은 필수입니다.")
	@Email
	@Size(max = 100)
	private String userId;

	@Schema(description = "비밀번호", example = "Passw0rd")
	@NotBlank(message = "비밀번호는 필수입니다.")
	private String password;
}
