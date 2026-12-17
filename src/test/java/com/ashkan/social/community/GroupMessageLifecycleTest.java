package com.ashkan.social.community;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.model.ChatGroup;
import com.ashkan.social.model.GroupMessage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GroupMessageLifecycleTest {
    @Test
    void messageCanBePinnedAndUnpinned() {
        AppUser owner = new AppUser("owner", "owner@example.test", "encoded", "Owner");
        ChatGroup group = new ChatGroup("Design Circle", "A design community", "GROUP", "PUBLIC", owner);
        GroupMessage message = new GroupMessage(group, owner, "Announcement");
        message.setPinned(true);
        assertTrue(message.isPinned());
        assertNotNull(message.getPinnedAt());
        message.setPinned(false);
        assertFalse(message.isPinned());
        assertNull(message.getPinnedAt());
    }

    @Test
    void messageCanBeEditedAndRedactedWithoutLosingItsAuditIdentity() {
        AppUser owner = new AppUser("owner", "owner@example.test", "encoded", "Owner");
        ChatGroup group = new ChatGroup("Design Circle", "A design community", "GROUP", "PUBLIC", owner);
        GroupMessage message = new GroupMessage(group, owner, "First draft");

        message.edit("Updated draft");
        assertEquals("Updated draft", message.getContent());
        assertTrue(message.isEdited());
        assertFalse(message.isDeleted());

        message.redact();
        assertEquals("", message.getContent());
        assertTrue(message.isDeleted());
        assertTrue(message.isEdited());
    }
}
