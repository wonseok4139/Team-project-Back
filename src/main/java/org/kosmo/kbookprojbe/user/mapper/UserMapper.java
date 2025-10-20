package org.kosmo.kbookprojbe.user.mapper;

// UserMapper.java
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.kosmo.kbookprojbe.user.dto.*;

@Mapper
public interface UserMapper {

//	이메일로 사용자 존재 여부 확인
	boolean existsByEmail(String userId);

//	사용자 회원가입
	int insertUser(UserSignUpRequestDto userSignUpRequestDto);

//	이메일로 사용자 조회 + token
	UserDto findByEmail(String email);

//	사용자 ID로 사용자 조회 + token
	UserDto findById(String userId);

//	사용자 정보 수정
	int updateUser(UserUpdateRequestDto updateRequest);

//	사용자 삭제 (탈퇴)
	int deleteUser(UserDeleteRequestDto deleteRequest);

	// 비밀번호 조회 / 비밀번호 검증용 사용자 조회
	String getPasswordByUserId(String userId);

	//리프레시 토큰 관련
	// Refresh Token 저장 (MERGE INTO / String userId, String refreshToken, java.util.Date expiresAt)
	void saveRefreshToken(RefreshTokenRequestDto refreshTokenRequest);

	// Refresh Token 조회
	String findRefreshTokenByUserId(String userId);

	// Refresh Token 삭제 (로그아웃)
	void deleteRefreshToken(String userId);
}