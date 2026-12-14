package com.example.employeemanagementapi.security;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.function.Function;

@Service
public class JwtService {
 @Value("${app.jwt.secret}") private String secret;
 @Value("${app.jwt.expiration-ms}") private long expirationMs;
 private SecretKey key(){return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));}
 public String generateToken(UserDetails user){Date now=new Date();return Jwts.builder().subject(user.getUsername()).issuedAt(now).expiration(new Date(now.getTime()+expirationMs)).signWith(key()).compact();}
 public String extractUsername(String token){return extractClaim(token,Claims::getSubject);}
 public <T>T extractClaim(String token,Function<Claims,T> resolver){return resolver.apply(Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload());}
 public boolean isTokenValid(String token,UserDetails user){try{return user.getUsername().equals(extractUsername(token)) && extractClaim(token,Claims::getExpiration).after(new Date());}catch(RuntimeException ex){return false;}}
}
