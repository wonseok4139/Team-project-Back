package org.kosmo.kbookprojbe.common.util;

// JwtTokenProvider.java
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

@Slf4j
@Component
public class JwtTokenProvider {

	private final Key key;
	private final long tokenExpiration;

	public JwtTokenProvider(@Value("${jwt.secret}") String secret,
							@Value("${jwt.expiration}") long tokenExpiration) {
		// Base64로 저장된 secret을 디코딩해서 Key 객체로 변환
		this.key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret));
		this.tokenExpiration = tokenExpiration;
	}

	/** 토큰 생성 */
	public String createToken(String email, String userId) {
		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + tokenExpiration);

		return Jwts.builder()
				.subject(userId)
				.claim("email", email)
				.issuedAt(now)
				.expiration(expiryDate)
//				.signWith(key, Jwts.SIG.HS256)
				.signWith(key)
				.compact();
	}

	// 리프레시 토큰
	public String createRefreshToken(String userId) {
		long refreshExpiration = 7L * 24 * 60 * 60 * 1000; // 7일
//		long refreshExpiration = 10 * 1000; // 10초 >> 테스트용

		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + refreshExpiration);

		return Jwts.builder()
				.setSubject(userId)
				.setIssuedAt(now)
				.setExpiration(expiryDate)
				.signWith(key)
				.compact();
	}

	/** 토큰에서 userId 추출 */
	public String getUserIdFromToken(String token) {
		Claims claims = Jwts.parser()
				.setSigningKey(key) // key를 사용하여 서명 검증
				.build()
				.parseClaimsJws(token) // parseSignedClaims → parseClaimsJws
				.getBody();

		return claims.getSubject();
	}

	/** 토큰에서 이메일 추출 */
	public String getEmailFromToken(String token) {
		Claims claims = Jwts.parser()
				.setSigningKey(key)
				.build()
				.parseClaimsJws(token)
				.getBody();

		return claims.get("email", String.class);
	}

	/** 토큰 유효성 검증 */
	public boolean validateToken(String token) {
		try {
			Jwts.parser()
					.setSigningKey(key)
					.build()
					.parseClaimsJws(token);
			return true;
		} catch (SecurityException e) {
			log.error("Invalid JWT signature");
		} catch (MalformedJwtException e) {
			log.error("Invalid JWT token");
		} catch (UnsupportedJwtException e) {
			log.error("Unsupported JWT token");
		} catch (JwtException e ){
			log.error("Invalid JWT token: {}", e.getMessage());
		} catch (IllegalArgumentException e) {
			log.error("JWT claims string is empty");
		}
		return false;
	}

	public Long getTokenExpiration() {
		return tokenExpiration;
	}
}

