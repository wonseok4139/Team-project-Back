package org.kosmo.kbookprojbe.user.service;

// UserService.java
import org.kosmo.kbookprojbe.common.util.JwtTokenResponseDto;
import org.kosmo.kbookprojbe.user.dto.*;

public interface UserService {

//	 * 회원가입
	void signUp(UserSignUpRequestDto signUpRequest);

//	 * 로그인
	JwtTokenResponseDto login(UserLoginRequestDto loginRequest);
	//리프레시 토큰
//	JwtTokenResponseDto login(UserLoginRequestDto dto);
	JwtTokenResponseDto refreshToken(RefreshTokenRequestDto rfTokenRequest);
	void logout(String userId);

//	 * 사용자 정보 조회
	UserDto getUserInfo(String userId);

//	 * 사용자 정보 수정
	void updateUser(UserUpdateRequestDto updateRequest);

//	 * 회원 탈퇴
	void deleteUser(UserDeleteRequestDto deleteRequest);

//	 * 이메일 중복 확인
	boolean isEmailExists(String email);


}

