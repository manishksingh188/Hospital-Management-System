package com.codingshuttle.youtube.hospitalManagement.security;

import com.codingshuttle.youtube.hospitalManagement.entity.User;
import com.codingshuttle.youtube.hospitalManagement.entity.type.AuthProviderType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Utility class for authentication-related operations.
 * Handles JWT token generation/validation and OAuth2 provider-specific logic.
 */
@Component
@Slf4j
public class AuthUtil {

    /**
     * JWT secret key loaded from application.properties file.
     * This key is used to sign and verify JWT tokens.
     * IMPORTANT: Keep this key secure and never expose it in version control.
     */
    @Value("${jwt.secretKey}") // we have included this in the application.properties file
    private String jwtSecretKey;

    /**
     * Converts the string secret key from properties into a SecretKey object.
     * The JWT library requires a SecretKey object (not a plain String) for signing/verification.
     * 
     * @return SecretKey object for HMAC-SHA algorithms
     */
    private SecretKey getSecretKey() {
        // Keys.hmacShaKeyFor() converts the string bytes into a cryptographic key
        // that can be used for HMAC-SHA signing and verification
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a complete JWT access token for a user.
     * The token contains: header + payload (claims) + signature
     * 
     * Token structure:
     * - Header: Algorithm (HS256) and type (JWT)
     * - Payload: Username (subject), userId, issuedAt, expiration
     * - Signature: Created using the secret key to ensure token integrity
     * 
     * @param user The user entity for whom the token is generated
     * @return Complete JWT token string (header.payload.signature)
     */
    public String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(user.getUsername()) // Sets the subject claim (typically username)
                .claim("userId", user.getId().toString()) // Adds custom claim for user ID
                .issuedAt(new Date()) // Sets when the token was issued (iat claim)
                .expiration(new Date(System.currentTimeMillis() + 1000*60*10)) // Token expires in 10 minutes (600,000 ms)
                .signWith(getSecretKey()) // Secret key is used to create signature part of the token
                .compact(); // Builds the final token string: header.payload.signature
    } 

    /**
     * Extracts and returns the username from a JWT token.
     * This method also validates the token's signature to ensure it hasn't been tampered with.
     * 
     * Process:
     * 1. Parses the token
     * 2. Verifies the signature using the secret key (throws exception if invalid)
     * 3. Extracts the payload (claims)
     * 4. Returns the subject (username) from the claims
     * 
     * @param token The JWT token string to parse
     * @return Username extracted from the token's subject claim
     * @throws Exception if token is invalid, expired, or signature doesn't match
     */
    public String getUsernameFromToken(String token) {
        // Parse the token and verify its signature
        Claims claims =  Jwts.parser()
                .verifyWith(getSecretKey()) // Verify signature using the same secret key used to sign
                .build()
                .parseSignedClaims(token) // Parse and validate the signed token
                .getPayload(); // Extract the payload (claims) from the token
        return claims.getSubject(); // Return the subject claim which contains the username
    }

    /**
     * Maps OAuth2 registration ID (provider name) to our internal AuthProviderType enum.
     * This is used to identify which OAuth2 provider (Google, GitHub, Facebook) the user authenticated with.
     * 
     * @param registrationId The OAuth2 provider registration ID (e.g., "google", "github", "facebook")
     * @return Corresponding AuthProviderType enum value
     * @throws IllegalArgumentException if the provider is not supported
     */
    public AuthProviderType getProviderTypeFromRegistrationId(String registrationId) {
        return switch (registrationId.toLowerCase()) {
            case "google" -> AuthProviderType.GOOGLE;
            case "github" -> AuthProviderType.GITHUB;
            case "facebook" -> AuthProviderType.FACEBOOK;
            default -> throw new IllegalArgumentException("Unsupported OAuth2 provider: " + registrationId);
        };
    }

    /**
     * Determines the unique provider ID for a user from OAuth2 provider data.
     * Each OAuth2 provider has a different attribute name for their unique user identifier:
     * - Google: "sub" (subject)
     * - GitHub: "id" (user ID)
     * 
     * This ID is used to link OAuth2 accounts to users in our database.
     * 
     * @param oAuth2User The OAuth2 user object containing provider attributes
     * @param registrationId The OAuth2 provider name (e.g., "google", "github")
     * @return Unique provider-specific user ID
     * @throws IllegalArgumentException if provider is unsupported or ID cannot be determined
     */
    public String determineProviderIdFromOAuth2User(OAuth2User oAuth2User, String registrationId) {
        // Extract provider-specific unique identifier
        String providerId = switch (registrationId.toLowerCase()) {
            case "google" -> oAuth2User.getAttribute("sub"); // Google uses "sub" as unique identifier
            case "github" -> oAuth2User.getAttribute("id").toString(); // GitHub uses "id" as unique identifier

            default -> {
                log.error("Unsupported OAuth2 provider: {}", registrationId);
                throw new IllegalArgumentException("Unsupported OAuth2 provider: " + registrationId);
            }
        };

        // Validate that we successfully extracted a provider ID
        if (providerId == null || providerId.isBlank()) {
            log.error("Unable to determine providerId for provider: {}", registrationId);
            throw new IllegalArgumentException("Unable to determine providerId for OAuth2 login");
        }
        return providerId;
    }

    /**
     * Determines the username for a user from OAuth2 provider data.
     * Priority order:
     * 1. Email (if available) - preferred as it's most reliable
     * 2. Provider-specific username attribute (Google: "sub", GitHub: "login")
     * 3. Fallback to providerId if nothing else is available
     * 
     * @param oAuth2User The OAuth2 user object containing provider attributes
     * @param registrationId The OAuth2 provider name (e.g., "google", "github")
     * @param providerId The unique provider ID (used as fallback)
     * @return Username to use for the user account
     */
    public String determineUsernameFromOAuth2User(OAuth2User oAuth2User, String registrationId, String providerId) {
        // First, try to get email (most reliable identifier)
        String email = oAuth2User.getAttribute("email");
        if (email != null && !email.isBlank()) {
            return email; // Use email as username if available
        }
        
        // If no email, use provider-specific username attribute
        return switch (registrationId.toLowerCase()) {
            case "google" -> oAuth2User.getAttribute("sub"); // Google's subject identifier
            case "github" -> oAuth2User.getAttribute("login"); // GitHub username
            default -> providerId; // Fallback to provider ID if no other option
        };
    }



}
