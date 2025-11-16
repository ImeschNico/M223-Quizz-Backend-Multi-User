package com.wiss.quizbackend.service;


import com.wiss.quizbackend.entity.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Service für JWT Token Generation und Validation.
 *
 * Verantwortlichkeiten:
 * - JWT Token generieren mit Claims
 * - Token validieren (Signatur + Expiration)
 * - Claims aus Token extrahieren
 *
 * JWT Struktur:
 * Header.Payload.Signature
 *
 * Claims (Payload) enthält:
 * - sub: Subject (Username)
 * - role: User Rolle
 * - iat: Issued At (Zeitpunkt der Erstellung)
 * - exp: Expiration (Ablaufzeit)
 */
@Service
public class JwtService {

    /**
     * Secret Key aus application.properties.
     * WICHTIG: In Production als Environment Variable!
     */
    @Value("${jwt.secret}")
    private String secretKey;

    /**
     * Token Gültigkeit in Millisekunden (24h = 86400000ms).
     */
    @Value("${jwt.expiration}")
    private Long expirationTime;

    /**
     * Generiert einen JWT Token für einen User.
     *
     * Claims die gesetzt werden:
     * - sub: Username (Standard JWT Claim)
     * - role: User Rolle (Custom Claim)
     * - iat: Issued At Timestamp
     * - exp: Expiration Timestamp
     *
     * @param username Der Username des Users
     * @param role Die Rolle des Users (ADMIN oder PLAYER)
     * @return JWT Token als String
     */
    public String generateToken(String username, String role) {
        //1. Claims Map erstellen
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);

        //2. Token bauen
        return Jwts.builder()
                .setClaims(claims)      //Custom claims
                .setSubject(username)   //Standard Claim
                .setIssuedAt(new Date(System.currentTimeMillis()))   //Jetzt
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) //+24h
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)       //Signieren
                .compact(); //ZU String konventieren
    }

    /**
     * Extrahiert den Username aus einem Token.
     *
     * @param token Der JWT Token
     * @return Der Username (Subject)
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);

    }

    /**
     * Extrahiert die Rolle aus einem Token.
     *
     * @param token Der JWT Token
     * @return Die Rolle als String
     */
    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    /**
     * Extrahiert das Expiration Date aus einem Token.
     *
     * @param token Der JWT Token
     * @return Das Ablaufdatum
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generische Methode um einen spezifischen Claim zu extrahieren.
     *
     * @param token Der JWT Token
     * @param claimsResolver Function die den Claim extrahiert
     * @return Der extrahierte Claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extrahiert alle Claims aus einem Token.
     *
     * @param token Der JWT Token
     * @return Alle Claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Prüft, ob ein Token abgelaufen ist.
     *
     * @param token Der JWT Token
     * @return true wenn abgelaufen
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validiert einen Token.
     *
     * Prüft:
     * 1. Username stimmt mit dem User überein
     * 2. Token ist nicht abgelaufen
     *
     * @param token Der JWT Token
     * @param username Der Username zum Vergleich
     * @return true wenn Token gültig
     */
    public Boolean validateToken(String token, String username) {
        final String extractUsername = extractUsername(token);
        return extractUsername.equals(username) && !isTokenExpired(token);
    }

    /**
     * Erstellt den Signing Key aus dem Secret String.
     *
     * HMAC SHA256 benötigt mindestens 256 Bit (32 Bytes).
     *
     * @return Der Signing Key
     */
    private Key getSigningKey() {
        byte[] KeyBytes = secretKey.getBytes();
        return Keys.hmacShaKeyFor(KeyBytes);
    }
}

























