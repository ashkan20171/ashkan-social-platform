package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DirectMessageLifecycleTest {
    @Test
    void editingUpdatesContentAndTimestamp() {
        AppUser sender = new AppUser("sender_dm", "sender_dm@test.example", "encoded", "Sender");
        AppUser recipient = new AppUser("recipient_dm", "recipient_dm@test.example", "encoded", "Recipient");
        DirectMessage message = new DirectMessage(sender, recipient, "original");
        message.edit("updated");
        assertEquals("updated", message.getContent());
        assertNotNull(message.getEditedAt());
        assertFalse(message.isDeleted());
    }

    @Test
    void deletingMarksMessageAndRemovesItsBody() {
        AppUser sender = new AppUser("sender_dm2", "sender_dm2@test.example", "encoded", "Sender");
        AppUser recipient = new AppUser("recipient_dm2", "recipient_dm2@test.example", "encoded", "Recipient");
        DirectMessage message = new DirectMessage(sender, recipient, "secret text");
        message.deleteForEveryone();
        assertTrue(message.isDeleted());
        assertEquals("", message.getContent());
        assertNotNull(message.getDeletedAt());
    }
}
