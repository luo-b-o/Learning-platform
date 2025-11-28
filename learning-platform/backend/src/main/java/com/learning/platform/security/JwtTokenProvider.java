package com.learning.platform.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private int jwtExpiration;

    private Key key;

    @PostConstruct
    public void init() {
        // 使用更安全的密钥生成方式
        String base64EncodedSecretKey = Base64.getEncoder().encodeToString(jwtSecret.getBytes());
        this.key = Keys.hmacShaKeyFor(base64EncodedSecretKey.getBytes());
    }

    // 生成JWT令牌
    public String generateToken(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        return Jwts.builder()
                .setSubject(Long.toString(userPrincipal.getId()))
                .claim("role", userPrincipal.getAuthorities())
                .claim("username", userPrincipal.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(key)
                .compact();
    }

    // 从JWT令牌中获取用户ID
    public Long getUserIdFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();

        return Long.parseLong(claims.getSubject());
    }

    // 验证JWT令牌
    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(authToken);
            return true;
        } catch (SignatureException ex) {
            System.out.println("无效的JWT签名");
        } catch (MalformedJwtException ex) {
            System.out.println("无效的JWT令牌");
        } catch (ExpiredJwtException ex) {
            System.out.println("过期的JWT令牌");
        } catch (UnsupportedJwtException ex) {
            System.out.println("不支持的JWT令牌");
        } catch (IllegalArgumentException ex) {
            System.out.println("JWT声明字符串为空");
        }
        return false;
    }
} 