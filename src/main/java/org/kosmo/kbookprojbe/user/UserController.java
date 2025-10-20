package org.kosmo.kbookprojbe.user;

// UserController.java
import org.kosmo.kbookprojbe.common.ApiResponse;
import org.kosmo.kbookprojbe.common.util.JwtTokenResponseDto;
import org.kosmo.kbookprojbe.user.dto.*;
import org.kosmo.kbookprojbe.user.service.UserService;
import org.kosmo.kbookprojbe.common.util.SecurityUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Tag(name = "User API")
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@Operation(summary = "회원가입")
	@PostMapping("/signup")
	public ResponseEntity<ApiResponse<Object>> signUp(@Valid @RequestBody UserSignUpRequestDto dto) {
		userService.signUp(dto);
		return ResponseEntity.status(201).body(ApiResponse.success(null, "회원가입이 완료되었습니다."));
	}

	@Operation(summary = "로그인")
	@PostMapping("/login")
	public ResponseEntity<ApiResponse<JwtTokenResponseDto>> login(@Valid @RequestBody UserLoginRequestDto dto) {
		JwtTokenResponseDto token = userService.login(dto);
		return ResponseEntity.ok(ApiResponse.success(token, "로그인 성공"));
	}

	@Operation(summary = "리프레시 토큰으로 액세스 토큰 재발급")
	@PostMapping("/refresh")
	public ResponseEntity<ApiResponse<JwtTokenResponseDto>> refresh(@RequestBody RefreshTokenRequestDto dto) {
		JwtTokenResponseDto token = userService.refreshToken(dto);
		return ResponseEntity.ok(ApiResponse.success(token, "토큰 재발급 성공"));
	}

	@Operation(summary = "로그아웃 (리프레시 토큰 삭제)")
	@PostMapping("/logout")
	public ResponseEntity<ApiResponse<Object>> logout() {
		String userId = SecurityUtil.getCurrentUserId();
		if (userId == null) return ResponseEntity.status(401)
				.body(ApiResponse.error("AUTH_REQUIRED", "로그인이 필요합니다."));
		userService.logout(userId);

		// 세션/인증 컨텍스트 제거
		SecurityContextHolder.clearContext();

		return ResponseEntity.ok(ApiResponse.success(null, "로그아웃 완료"));
	}

	@Operation(summary = "내 정보 조회")
	@PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
	@GetMapping("/myPage")
	public ResponseEntity<ApiResponse<UserDto>> getMyInfo() {
		String userId = SecurityUtil.getCurrentUserId();
		if (userId == null) return ResponseEntity.status(401).body(ApiResponse.error("AUTH_REQUIRED", "로그인이 필요합니다."));
		UserDto user = userService.getUserInfo(userId);
		return ResponseEntity.ok(ApiResponse.success(user));
	}

	@Operation(summary = "회원정보 수정")
	@PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
	@PutMapping("/modifyUser")
	public ResponseEntity<ApiResponse<Object>> updateMyInfo(@Valid @RequestBody UserUpdateRequestDto dto) {
		String userId = SecurityUtil.getCurrentUserId();
		if (userId == null)
			return ResponseEntity.status(401)
					.body(ApiResponse.error("AUTH_REQUIRED", "로그인이 필요합니다."));

		// 로그인한 사용자 ID를 DTO에 세팅
		dto.setUserId(userId);

		// Service 호출
		userService.updateUser(dto);

		return ResponseEntity.ok(ApiResponse.success(null, "회원정보가 수정되었습니다."));
	}

	@Operation(summary = "회원 탈퇴 (soft-delete)")
	@PreAuthorize("hasAnyRole('USER','ADMIN','MASTER')")
	@PostMapping("/deleteUser")
	public ResponseEntity<ApiResponse<Object>> deleteMyAccount(@RequestBody UserDeleteRequestDto dto) {
		String userId = SecurityUtil.getCurrentUserId();
		if (userId == null)
			return ResponseEntity.status(401)
					.body(ApiResponse.error("AUTH_REQUIRED", "로그인이 필요합니다."));
		// 로그인한 사용자 ID를 DTO에 세팅
		dto.setUserId(userId);

		// Service 호출
		userService.deleteUser(dto);
		return ResponseEntity.ok(ApiResponse.success(null, "회원탈퇴가 정상 처리되었습니다."));
	}
}
