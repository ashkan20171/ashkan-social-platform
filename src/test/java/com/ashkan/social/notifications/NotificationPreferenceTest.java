package com.ashkan.social.notifications;

import com.ashkan.social.model.NotificationPreference;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotificationPreferenceTest {
    @Test void newPreferenceEnablesEveryCategoryByDefault() {
        NotificationPreference preference = new NotificationPreference(7L);
        assertTrue(preference.allows("LIKE"));
        assertTrue(preference.allows("COMMENT"));
        assertTrue(preference.allows("FOLLOW"));
        assertTrue(preference.allows("MESSAGE"));
        assertTrue(preference.allows("SYSTEM"));
    }

    @Test void disabledCategoriesAreFilteredIndependently() {
        NotificationPreference preference = new NotificationPreference(7L);
        preference.update(false, true, false, true, true);
        assertFalse(preference.allows("LIKE"));
        assertTrue(preference.allows("COMMENT"));
        assertFalse(preference.allows("FOLLOW"));
        assertTrue(preference.allows("MESSAGE"));
        assertTrue(preference.allows("SYSTEM"));
    }
}
