package org.kosmo.kbookprojbe.common.util;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Base64;

public class JwtSecretKeyGenerator {
	public static void main(String[] args) {
		// HS256 알고리즘 기준으로 안전한 랜덤 키 생성
		Key key = Keys.secretKeyFor(SignatureAlgorithm.HS256);

		// Base64 인코딩
		String base64Key = Base64.getEncoder().encodeToString(key.getEncoded());

//		System.out.println("🔑 Generated JWT Secret Key (Base64):");
//		System.out.println(base64Key);
	}
}
