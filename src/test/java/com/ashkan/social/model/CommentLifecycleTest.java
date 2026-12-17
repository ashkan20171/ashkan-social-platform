package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CommentLifecycleTest {
    @Test void repliesKeepTheirParentAndPost() {
        AppUser author = new AppUser("author", "author@example.com", "encoded", "Author");
        AppUser replier = new AppUser("replier", "replier@example.com", "encoded", "Replier");
        Post post = new Post(author, "A post", null);
        Comment parent = new Comment(author, post, "Parent comment");
        Comment reply = new Comment(replier, post, parent, "A reply");
        assertSame(parent, reply.getParent());
        assertSame(post, reply.getPost());
        assertEquals("A reply", reply.getContent());
    }

    @Test void editAndRedactionPreserveCommentIdentityAndThreadContent() {
        AppUser author = new AppUser("author", "author@example.com", "encoded", "Author");
        Post post = new Post(author, "A post", null);
        Comment comment = new Comment(author, post, "Original");
        comment.edit("Updated");
        assertEquals("Updated", comment.getContent());
        assertNotNull(comment.getEditedAt());
        comment.redact();
        assertTrue(comment.isDeleted());
        assertEquals("", comment.getContent());
        assertNotNull(comment.getEditedAt());
    }
}
