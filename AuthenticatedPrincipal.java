package com.womensafety.security;

/**
 * Lightweight principal object stored in the SecurityContext after a JWT
 * is successfully validated. Controllers/services can pull the current
 * user's id, email/username and role from this via @AuthenticationPrincipal.
 */
public class AuthenticatedPrincipal {

    private final Long id;
    private final String username;
    private final String role;

    public AuthenticatedPrincipal(Long id, String username, String role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }
}
