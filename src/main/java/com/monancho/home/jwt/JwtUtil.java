package com.monancho.home.jwt;

import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Component
public class JwtUtil {
	
	@Value("${jwt.secret}") // 토큰을 생성하는 비밀키
	private String secret; // application.properties 내에 선언되어 있는 jwt.secret 값 가져와 저장
	
	@Value("${jwt.expiration}") // 토큰의 유효시간
	private Long expiration;
	
	// 토큰 생성
	public String genrateToken(String username) {
		return Jwts.builder()
				.setSubject(username) // 인증 받을 사용자 이름
				.setIssuedAt(new Date()) // 토큰 발급된 시간
				.setExpiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(SignatureAlgorithm.HS256, secret)
				.compact();
	}
	
	// 토큰에서 사용자 이름 추출(username)
	public String extractUsername(String token) {
		return Jwts.parser()
				.setSigningKey(secret)
				.parseClaimsJws(token)
				.getBody()
				.getSubject();
	}
	

}

