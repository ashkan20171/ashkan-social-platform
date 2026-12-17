package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AppUserGovernanceTest {
    @Test void newAccountsAreEnabled() {
        AppUser user = new AppUser("tester", "test@example.com", "hash", "Tester");
        assertTrue(user.isEnabled());
    }

    @Test void suspendAndActivateTransitionsAreReversible() {
        AppUser user = new AppUser("tester", "test@example.com", "hash", "Tester");
        user.suspend("Policy violation");
        assertFalse(user.isEnabled());
        assertEquals("Policy violation", user.getSuspensionReason());
        assertNotNull(user.getSuspendedAt());
        user.activate();
        assertTrue(user.isEnabled());
        assertNull(user.getSuspensionReason());
        assertNull(user.getSuspendedAt());
    }
}
