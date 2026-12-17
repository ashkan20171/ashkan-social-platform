package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PostLifecycleTest {
    private Post post() {
        return new Post(new AppUser("writer", "writer@example.test", "hashed", "Writer"), "Hello", null);
    }

    @Test
    void editRecordsEditedTimestampAndReplacesContent() {
        Post post = post();
        post.edit("Updated", "/uploads/image.png");
        assertEquals("Updated", post.getContent());
        assertEquals("/uploads/image.png", post.getImageUrl());
        assertNotNull(post.getEditedAt());
    }

    @Test
    void draftCanBePublished() {
        Post post = post();
        post.saveAsDraft();
        assertTrue(post.isDraft());
        post.publish();
        assertFalse(post.isDraft());
    }

    @Test
    void deletedPostCanBeRestoredAndLosesPinnedState() {
        Post post = post();
        post.pin();
        assertTrue(post.isPinned());
        post.softDelete();
        assertNotNull(post.getDeletedAt());
        assertFalse(post.isPinned());
        post.restore();
        assertNull(post.getDeletedAt());
    }

    @Test
    void pinAndUnpinAreReversible() {
        Post post = post();
        post.pin();
        assertTrue(post.isPinned());
        assertNotNull(post.getPinnedAt());
        post.unpin();
        assertFalse(post.isPinned());
        assertNull(post.getPinnedAt());
    }
}
