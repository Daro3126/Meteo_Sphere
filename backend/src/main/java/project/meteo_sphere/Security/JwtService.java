package project.meteo_sphere.Security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    // Key used to sign and verify JWTs
    private final Key key;

    // Token expiration time in milliseconds (configured in application.properties)
    private final long expirationTime;

    /**
     * Constructor initializes the secret key and expiration time.
     * The secret is converted into a cryptographic HMAC key.
     */
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration}") long expirationTime) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.expirationTime = expirationTime;
    }

    /**
     * Generates a signed JWT for a given user email.
     * The token includes:
     *  - subject (user's email)
     *  - issued date
     *  - expiration date
     *  - signature using HS256 algorithm
     */
    public String generateToken(String mail) {
        return Jwts.builder()
                .setSubject(mail)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Extracts the user email from the token.
     * Throws an exception if the token is invalid or tampered with.
     */
    public String extractMail(String token) {
        return getClaims(token).getSubject();
    }

    /**
     * Validates the token for a specific user email.
     * Checks that the subject matches and the token is not expired.
     */
    public boolean isTokenValid(String token, String mail) {
        return extractMail(token).equals(mail) && !isTokenExpired(token);
    }

    /**
     * Checks if the token has expired by comparing the expiration date with the current time.
     */
    private boolean isTokenExpired(String token) {
        return getClaims(token).getExpiration().before(new Date());
    }

    /**
     * Parses the JWT to retrieve its claims.
     * This also verifies the signature using the configured key.
     */
    private Claims getClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
