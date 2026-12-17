package com.ashkan.social.security;

import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/** Session-bound anti-CSRF token for state-changing JSON API requests. */
public final class SessionGuard {
    public static final String TOKEN_ATTRIBUTE = "csrfToken";
    public static final String HEADER_NAME = "X-Ashkan-CSRF";
    private SessionGuard() {}

    public static String issue(HttpSession session) {
        String token = UUID.randomUUID().toString() + UUID.randomUUID();
        session.setAttribute(TOKEN_ATTRIBUTE, token);
        return token;
    }

    public static boolean valid(HttpSession session, String supplied) {
        Object expected = session.getAttribute(TOKEN_ATTRIBUTE);
        if (!(expected instanceof String token) || supplied == null) return false;
        return MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
    }
}
