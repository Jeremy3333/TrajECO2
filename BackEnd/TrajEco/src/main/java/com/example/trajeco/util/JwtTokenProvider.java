package com.example.trajeco.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.trajeco.entity.User;
import com.example.trajeco.repository.UserRepository;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Component
public class JwtTokenProvider {

    private static final String ISSUER_NAME = "trajEco";
    private static final SecretKey KEY = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS512);

    @Autowired
    private UserRepository userRepository;

    @Value("${jwt.expirationMs}")
    private int jwtExpirationMs;

    /**
     * Generates a token for a "simple" user.
     * @param user The user (login and name will be in the token).
     * @return The generated token.
     */
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setIssuer(ISSUER_NAME)
                .setSubject(user.getLogin())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .claim("name", user.getLogin())
                .claim("type", user.getType().toString()) // Add user type to the token
                .signWith(KEY)
                .compact();
    }

    /**
     * Retrieves the user type from the token.
     * @param token The JWT to analyze.
     * @return The user type contained in the token.
     */
    public String getTypeFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return (String) claims.get("type");
    }

    /**
     * Retrieves the login of the user contained in the token.
     * @param token The JWT to analyze.
     * @return The login of the user contained in the token.
     */
    public String getLoginFromToken(String token) {
        Claims claims = getClaimsFromToken(token);
        return claims.getSubject(); // The login is stored as the subject
    }

    /**
     * Generates a token with the properties passed as parameters.
     * @param claims A <code>Map&lt;String, Object&gt;</code> containing the properties to add as claims.
     * @return The generated token.
     */
    public String generateToken(Map<String, Object> claims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);
        return Jwts.builder()
                .setIssuer(ISSUER_NAME)
                .setSubject((String) claims.get("login"))
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .addClaims(claims)
                .signWith(KEY)
                .compact();
    }

    /**
     * Retrieves all claims contained in the token.
     * @param token The JWT to analyze.
     * @return A set of <code>Claims</code> (inherits from <code>Map&lt;String, Object&gt;</code>).
     */
    public Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(KEY)
                .parseClaimsJws(token)
                .getBody();
    }


    public Boolean isUserLoggedIn(String token) {
        Claims claims = getClaimsFromToken(token);
        String login = claims.getSubject();
        User user = userRepository.findById(login)
        .orElseThrow(() -> new IllegalArgumentException("User not found."));;
        if (user != null) {
            return user.isLoggedIn(); // Check if the user is logged in
        }
        return false; // User not found
    }



    public String GetEmailFromGoogleToken(String token) {
        return "email"; 
    }

    /**
     * Validates the token against the key.
     * @param token A <code>String</code> containing a JWT.
     * @return True if the parameter is a valid JWT and has been successfully verified, false otherwise.
     */
    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Generates a JWT for a user authenticated via Google OAuth.
     * @param googleClaims Claims from the Google OAuth token.
     * @return The generated JWT.
     */
    public String generateTokenForGoogle(Map<String, Object> googleClaims) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        return Jwts.builder()
                .setIssuer(ISSUER_NAME)
                .setSubject((String) googleClaims.get("email")) // Use email as the subject
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .addClaims(googleClaims) // Add Google claims to the JWT
                .signWith(KEY)
                .compact();
    }
}