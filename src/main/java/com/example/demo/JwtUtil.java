package com.example.demo;



import java.security.Key;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

public class JwtUtil {

    private static final String SECRET = "MyJwtSecretKeyForEcommerceApplication123456";

    private static Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public static Long getUserIdFromToken(String token) {

        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        Object userIdClaim = claims.get("userId");

        if (userIdClaim == null) {
            throw new RuntimeException("userId not found in token");
        }

        return Long.parseLong(userIdClaim.toString());
    }
}