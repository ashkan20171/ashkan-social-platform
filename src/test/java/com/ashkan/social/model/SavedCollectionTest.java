package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SavedCollectionTest {
    @Test void collectionsArePrivateByDefaultAndCanBeRenamed() {
        AppUser owner = new AppUser("owner", "owner@example.test", "encoded", "Owner");
        SavedCollection collection = new SavedCollection(owner, "Reading list");
        assertTrue(collection.isPrivate());
        collection.rename("Ideas");
        assertEquals("Ideas", collection.getName());
        collection.setPrivate(false);
        assertFalse(collection.isPrivate());
    }
}
