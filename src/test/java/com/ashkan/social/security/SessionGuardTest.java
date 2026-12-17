package com.ashkan.social.security;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import static org.junit.jupiter.api.Assertions.*;

class SessionGuardTest {
    @Test void issuedTokenIsBoundToSession() {
        HttpSession session = new MockHttpSession();
        String token = SessionGuard.issue(session);
        assertTrue(SessionGuard.valid(session, token));
        assertFalse(SessionGuard.valid(session, "wrong-token"));
        assertFalse(SessionGuard.valid(new MockHttpSession(), token));
    }

    @Test void missingTokenIsRejected() {
        assertFalse(SessionGuard.valid(new MockHttpSession(), null));
    }
}
