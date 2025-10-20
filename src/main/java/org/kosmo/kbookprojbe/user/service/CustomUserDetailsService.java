package org.kosmo.kbookprojbe.user.service;

// CustomUserDetailsService.java
import org.kosmo.kbookprojbe.user.dto.UserDto;
import org.kosmo.kbookprojbe.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserMapper userMapper;

	@Override
	public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
		UserDto user = userMapper.findById(userId);
		if (user == null) {
			throw new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + userId);
		}

		return new CustomUserDetails(user);
	}
}
