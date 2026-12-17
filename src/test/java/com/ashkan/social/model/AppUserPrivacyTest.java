package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AppUserPrivacyTest {
    @Test
    void newAccountsDefaultToPublicProfiles() {
        AppUser user = new AppUser("privacy_user", "privacy@example.test", "encoded", "Privacy User");
        assertEquals("PUBLIC", user.getProfileVisibility());
    }

    @Test
    void profileVisibilityCanBeChanged() {
        AppUser user = new AppUser("private_user", "private@example.test", "encoded", "Private User");
        user.setProfileVisibility("PRIVATE");
        assertEquals("PRIVATE", user.getProfileVisibility());
    }
}
