package com.enty.common.auth;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * JWT 生成与验签。网关和单体复用同一套，密钥必须一致（放配置中心/环境变量，勿写死）。
 */
@Component
public class JwtUtil {

    @Value("${auth.jwt.secret:default-secret-change-me}")
    private String secret;

    @Value("${auth.jwt.expire-seconds:7200}")
    private long expireSeconds;

    public String createToken(Long userId) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + expireSeconds * 1000);
        return Jwts.builder()
                .claim("userId", userId)
                .setIssuedAt(now)
                .setExpiration(exp)
                .signWith(SignatureAlgorithm.HS256, secret.getBytes())
                .compact();
    }

    /**
     * 验签并解析。失败返回 null，调用方按未授权处理。
     */
    public Claims verify(String token) {
        try {
            return Jwts.parser().setSigningKey(secret.getBytes()).parseClaimsJws(token).getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public Long getUserId(Claims claims) {
        Object v = claims.get("userId");
        return v == null ? null : Long.valueOf(v.toString());
    }
}
