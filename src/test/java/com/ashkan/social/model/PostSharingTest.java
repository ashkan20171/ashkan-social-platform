package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PostSharingTest {
    @Test
    void regularPostHasNoSharedOriginal() {
        AppUser author = new AppUser("author", "author@example.test", "hashed", "Author");
        Post post = new Post(author, "A regular post", null);

        assertFalse(post.isRepost());
        assertNull(post.getRepostOf());
    }

    @Test
    void repostAndQuotePointToOriginalPost() {
        AppUser originalAuthor = new AppUser("original", "original@example.test", "hashed", "Original");
        AppUser sharer = new AppUser("sharer", "sharer@example.test", "hashed", "Sharer");
        Post original = new Post(originalAuthor, "Original content", null);

        Post repost = new Post(sharer, "", null, original);
        Post quote = new Post(sharer, "My perspective", null, original);

        assertTrue(repost.isRepost());
        assertSame(original, repost.getRepostOf());
        assertTrue(quote.isRepost());
        assertSame(original, quote.getRepostOf());
        assertEquals("My perspective", quote.getContent());
    }
}
