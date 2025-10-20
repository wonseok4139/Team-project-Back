package org.kosmo.kbookprojbe.user.service;

// CustomUserDetails.java
import org.kosmo.kbookprojbe.user.dto.UserDto;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

public class CustomUserDetails implements UserDetails {

	private final UserDto user;

	public CustomUserDetails(UserDto user) {
		this.user = user;
	}

	public UserDto getUser() {
		return user;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		String roleName;
		switch (user.getRole()) {
			case 0: roleName = "ROLE_MASTER"; break;
			case 1: roleName = "ROLE_ADMIN"; break;
			default: roleName = "ROLE_USER";
		}
		return Collections.singletonList(new SimpleGrantedAuthority(roleName));
	}

	@Override
	public String getPassword() {
		return user.getPassword();
	}

	@Override
	public String getUsername() { return user.getUserId(); }

	@Override
	public boolean isAccountNonExpired() { return true; }

	@Override
	public boolean isAccountNonLocked() { return true; }

	@Override
	public boolean isCredentialsNonExpired() { return true; }

	@Override
	public boolean isEnabled() { return true; }
}
