package com.xianxia.game.config;

import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenProvider {

	private final String SECRET_KEY = "YourSecretKeyForJWTGeneration_ChangeThis1234567890";

	// Token 有效時間（7天）
	private final long EXPIRATION = 1000 * 60 * 60 * 24 * 7;

	public String generateToken(String username) {

		Date now = new Date();
		Date expiryDate = new Date(now.getTime() + EXPIRATION);

		return Jwts.builder().subject(username).issuedAt(now).expiration(expiryDate)
				.signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes())).compact();
	}

	public String getUsernameFromToken(String token) {
		return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes())).build().parseSignedClaims(token)
				.getPayload().getSubject();
	}

}
