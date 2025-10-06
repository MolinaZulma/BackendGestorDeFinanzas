package com.gestorfinanzas.demo.Auth;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;


/*Clase de utilidad o servicio que contiene la lógica para generar el token JWT 
(firmar el token con la clave secreta) y validar su caducidad. Es la 
herramienta que el controlador usa. */
@Component
public class JwtUtil {
    /*Clave secreta para firmar y verificar el token.
     * Se carga desde application.properties
     */
    @Value("${jwt.secret}")
    private String SECRET_KEY;

    /*tiempo de vida del token */
    private static final long EXPIRATION_TIME = 1000*60*60*10;

    /*Obtiene la clave de firma a partir del String secreto */
    private Key getSigningKey(){
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    /*1. Extraer el nombre de usuario del token */
    public String extractUsername(String token){
        return extractClaim(token, Claims::getSubject);
    }

    /*2. Extraer la fecha de expiración del token */
    public Date extractExpiration(String token){
        return extractClaim(token, Claims::getExpiration);
    }

    /*Método genérico para extraer un Claim */
    public <T> T  extractClaim(String token, Function<Claims, T> claimsResolver){
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /*Parsear el token y obtiene todos los claims */
    private Claims extractAllClaims(String token){
        return Jwts.parserBuilder()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .getBody();
    }

    /*3. Verificar si el token ha expirado */
    private Boolean isTokenExpired(String token){
        return extractExpiration(token).before(new Date());
    }

    /*4. Generar el token (método principal de login) */
    public String generateToken(UserDetails userDetails){
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, userDetails.getUsername());
    }

    /*Crea la estructura del token JWT */
    private String createToken(Map<String, Object> claims, String subject){
        return Jwts.builder()
            .setClaims(claims)
            .setSubject(subject)
            .setIssuedAt(new Date(System.currentTimeMillis()))
            .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
            .signWith(getSigningKey(), SignatureAlgorithm.HS256)
            .compact();
    }

    /*5. Validar el token */
    public Boolean validateToken(String token, UserDetails userDetails){
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }
    
}
