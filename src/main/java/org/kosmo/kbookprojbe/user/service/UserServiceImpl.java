package org.kosmo.kbookprojbe.user.service;

// UserServiceImpl.java
import org.kosmo.kbookprojbe.common.util.JwtTokenProvider;
import org.kosmo.kbookprojbe.common.util.JwtTokenResponseDto;
import org.kosmo.kbookprojbe.user.dto.*;
import org.kosmo.kbookprojbe.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

	private final UserMapper userMapper;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtTokenProvider jwtTokenProvider;

	@Override
	public void signUp(UserSignUpRequestDto signUpRequest) {
		// 이메일 중복 검사
		if (userMapper.existsByEmail(signUpRequest.getUserId())) {
			throw new IllegalArgumentException("이미 사용 중인 이메일입니다.");
		}

		// 비밀번호 암호화
		String encodedPassword = passwordEncoder.encode(signUpRequest.getPassword());
		signUpRequest.setPassword(encodedPassword);

		// 사용자 저장
		int result = userMapper.insertUser(signUpRequest);
		if (result != 1) {
			throw new RuntimeException("회원가입에 실패했습니다.");
		}

		log.info("회원가입 완료: {}", signUpRequest.getUserId());
	}

	@Override
	public JwtTokenResponseDto login(UserLoginRequestDto loginRequest) {
		try {
			// 사용자 인증
			Authentication authentication = authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(loginRequest.getUserId(), loginRequest.getPassword())
			);

			// 사용자 정보 조회
			UserDto user = userMapper.findById(loginRequest.getUserId());
			if (user == null) {
				throw new UsernameNotFoundException("존재하지 않는 이메일이거나 비밀번호가 틀렸습니다.");
			}

			// JWT 토큰 생성
			String accessToken = jwtTokenProvider.createToken(user.getEmail(), user.getUserId());
			String refreshToken = jwtTokenProvider.createRefreshToken(user.getUserId());
			Long expiresIn = jwtTokenProvider.getTokenExpiration();

			// RefreshTokenRequestDto 생성 및 expiresAt 설정
			RefreshTokenRequestDto refreshRequest = new RefreshTokenRequestDto();
			refreshRequest.setUserId(user.getUserId());
			refreshRequest.setRefreshToken(refreshToken);

			Date refreshExpiresAt = new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000);
			refreshRequest.setExpiresAt(refreshExpiresAt);

			userMapper.saveRefreshToken(refreshRequest);
//			userMapper.saveRefreshToken(user.getUserId(), refreshToken, refreshExpiresAt);

			log.info("로그인 성공: {}", loginRequest.getUserId());

			return JwtTokenResponseDto.builder()
					.accessToken(accessToken)
					.refreshToken(refreshToken)
					.tokenType("Bearer")
					.expiresIn(expiresIn)
					.userId(user.getUserId())
					.email(user.getEmail())
					.name(user.getName())
					.build();

		} catch (BadCredentialsException e) {
			log.warn("로그인 실패 - 잘못된 자격증명: {}", loginRequest.getUserId());
			throw new BadCredentialsException("존재하지 않는 이메일이거나 비밀번호가 틀렸습니다.");
		}
	}

	//리프레시 토큰
	@Override
	public JwtTokenResponseDto refreshToken(RefreshTokenRequestDto dto) {
		String savedToken = userMapper.findRefreshTokenByUserId(dto.getUserId());
		if (savedToken == null || !savedToken.equals(dto.getRefreshToken())) {
			throw new RuntimeException("INVALID_REFRESH_TOKEN");
		}

		UserDto user = userMapper.findById(dto.getUserId());
		if (user == null) {
			throw new UsernameNotFoundException("사용자를 찾을 수 없습니다.");
		}

		// 새로운 Access Token & Refresh Token 생성 (Rotation)
		String newAccessToken = jwtTokenProvider.createToken(user.getEmail(), user.getUserId());
		String newRefreshToken = jwtTokenProvider.createRefreshToken(user.getUserId());

		// DB에 새 Refresh Token 업데이트
//		userMapper.saveRefreshToken(user.getUserId(), newRefreshToken, refreshExpiresAt);
		RefreshTokenRequestDto refreshRequest = new RefreshTokenRequestDto();
		refreshRequest.setUserId(user.getUserId());
		refreshRequest.setRefreshToken(newRefreshToken);
		Date refreshExpiresAt = new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000);
		refreshRequest.setExpiresAt(refreshExpiresAt);
		userMapper.saveRefreshToken(refreshRequest);

		log.info("리프레시 토큰 재발급 완료: userId={}", user.getUserId());

		return JwtTokenResponseDto.builder()
				.accessToken(newAccessToken)
//				.refreshToken(savedToken)
				.refreshToken(newRefreshToken) // 새 토큰 반환
				.tokenType("Bearer")
				.expiresIn(jwtTokenProvider.getTokenExpiration())
				.userId(user.getUserId())
				.email(user.getEmail())
				.name(user.getName())
				.build();
	}

	@Override
	public void logout(String userId) {
		userMapper.deleteRefreshToken(userId);
	}

	@Override
	@Transactional(readOnly = true)
	public UserDto getUserInfo(String userId) {
		UserDto user = userMapper.findById(userId);
		if (user == null) {
			throw new UsernameNotFoundException("사용자를 찾을 수 없습니다.");
		}
		return user;
	}

	@Override
	public void updateUser(UserUpdateRequestDto updateRequest) {
		// 사용자 존재 확인
		UserDto existingUser = userMapper.findById(updateRequest.getUserId());
		if (existingUser == null) {
			throw new UsernameNotFoundException("사용자를 찾을 수 없습니다.");
		}

		// 비밀번호가 있는 경우 암호화
		if (updateRequest.getPassword() != null && !updateRequest.getPassword().trim().isEmpty()) {
			String encodedPassword = passwordEncoder.encode(updateRequest.getPassword());
			updateRequest.setPassword(encodedPassword);
		}

		// 사용자 정보 업데이트
		int result = userMapper.updateUser(updateRequest);
		if (result != 1) {
			throw new RuntimeException("사용자 정보 수정에 실패했습니다.");
		}

		log.info("사용자 정보 수정 완료: userId={}", updateRequest.getUserId());
	}

	@Override
	public void deleteUser(UserDeleteRequestDto deleteRequest) {
		// 사용자 존재 확인
		UserDto user = userMapper.findById(deleteRequest.getUserId());
		if (user == null) {
			throw new UsernameNotFoundException("사용자를 찾을 수 없습니다.");
		}

		// 현재 비밀번호 확인
		String currentPassword = userMapper.getPasswordByUserId(deleteRequest.getUserId());
		if (!passwordEncoder.matches(deleteRequest.getPassword(), currentPassword)) {
			throw new BadCredentialsException("비밀번호가 일치하지 않습니다.");
		}

		// 사용자 삭제
//		int result = userMapper.deleteUser(deleteRequest.getUserId());
		int result = userMapper.deleteUser(deleteRequest);
		if (result != 1) {
			throw new RuntimeException("회원 탈퇴에 실패했습니다.");
		}

		log.info("회원 탈퇴 완료: userId={}", deleteRequest.getUserId());
	}

	@Override
	@Transactional(readOnly = true)
	public boolean isEmailExists(String userId) {
		return userMapper.existsByEmail(userId);
	}
}

