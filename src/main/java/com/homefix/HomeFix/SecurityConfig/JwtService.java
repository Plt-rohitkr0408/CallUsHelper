package com.homefix.HomeFix.SecurityConfig;

import com.homefix.HomeFix.model.User;
import com.homefix.HomeFix.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {
    private final String secretKey ;
    private final UserRepository userRepository;

    public JwtService(@Value("${spring.secret.key}") String secretKey ,  UserRepository userRepository) {
        this.secretKey = secretKey;
        this.userRepository= userRepository;
    }

    public SecretKey getSecretKey(){
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String accessToken(String username){
        Date now =  new Date();
        User user =  userRepository.findByEmail(username);
        Date expire =  new Date(System.currentTimeMillis()+3600000);
        return Jwts.builder()
                .signWith(getSecretKey())
                .subject(username)
                .issuedAt(now)
                .expiration(expire)
                .claim("role",user.getRole().toString())
                .compact();
    }

    public String refreshToken(String username){
        Date now =  new Date();
        User user =  userRepository.findByEmail(username);
        Date expire =  new Date(System.currentTimeMillis()+86400000);
        return Jwts.builder()
                .signWith(getSecretKey())
                .subject(username)
                .issuedAt(now)
                .expiration(expire)
                .claim("role",user.getRole().toString())
                .compact();
    }

    public String getUsername(String token){
        return  extractToken(token,Claims::getSubject);
    }

    public Date getExpiration(String token){
        return extractToken(token,Claims::getExpiration);
    }

    public boolean isTokenExpired(String token){
        return getExpiration(token).before(new Date());
    }

    public boolean isTokenValid(String token, UserDetails userDetails){
        return getUsername(token).equalsIgnoreCase(userDetails.getUsername()) && !isTokenExpired(token);
    }

    public String getRole(String token){
        return (String) extractClaim(token).get("role");
    }

    public <T> T extractToken(String token, Function<Claims,T> claimsTFunction){
        Claims claims  = extractClaim(token);
        return claimsTFunction.apply(claims);
    }

    public Claims extractClaim(String token){
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
