package io.urls.utils;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.logging.Logger;

public final class JwtUtils {
    private static final String EMAIL_CLAIM = "email";
    private static final String FAMILY_NAME_CLAIM = "family_name";
    private static final String GIVEN_NAME_CLAIM = "given_name";
    private static final String PREFERRED_USERNAME_CLAIM = "preferred_username";
    private static final String NAME_CLAIM = "name";
    private static final Logger logger = Logger.getGlobal();

    private JwtUtils() {}

    public static JwtAuthenticationToken currentJwtAuthToken() {
        SecurityContext ctx = SecurityContextHolder.getContext();
        Authentication auth = ctx.getAuthentication();

        if (auth == null)
            throw new IllegalStateException("The current context has no authenticated users");
        if (!auth.isAuthenticated())
            throw new IllegalStateException("The user is not authenticated");
        if (!(auth instanceof JwtAuthenticationToken)) {
            logger.warning("The authentication is not using JWT tokens");
            throw new IllegalStateException("The user is not authenticated");
        }

        return (JwtAuthenticationToken) auth;
    }

    public static Jwt currentJwt() {
        return (Jwt) currentJwtAuthToken().getPrincipal();
    }

    public static String currentJwtRaw() {
        return currentJwt().getTokenValue();
    }

    public static String extractClaim(String name) {
        return currentJwt().getClaimAsString(name);
    }

    public static String currentEmail() {
        return extractClaim(EMAIL_CLAIM);
    }

    public static String currentGivenName() {
        if (extractClaim(GIVEN_NAME_CLAIM) == null) {
            return "";
        }
        else {
            return extractClaim(GIVEN_NAME_CLAIM);
        }
    }

    public static String currentName() {
        if (extractClaim(NAME_CLAIM) == null) {
            return "";
        }
        else {
            return extractClaim(NAME_CLAIM);
        }
    }

    public static String currentSurname() {
        if (extractClaim(FAMILY_NAME_CLAIM) == null) {
            return "";
        }
        else {
            return extractClaim(FAMILY_NAME_CLAIM);
        }
    }

    public static String currentPreferredUsername() {
        if (extractClaim(PREFERRED_USERNAME_CLAIM) == null) {
            return extractClaim(EMAIL_CLAIM).substring(0, extractClaim(EMAIL_CLAIM).indexOf("@"));
        } else {
            return extractClaim(PREFERRED_USERNAME_CLAIM);
        }
    }
}
