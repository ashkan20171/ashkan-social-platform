package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PostLikeTimestampTest {
    @Test
    void newLikeRecordsCreationTime() {
        AppUser user = new AppUser("liker", "liker@example.test", "hashed", "Liker");
        AppUser author = new AppUser("author", "author@example.test", "hashed", "Author");
        Post post = new Post(author, "Post", null);
        PostLike like = new PostLike(user, post);

        assertSame(user, like.getUser());
        assertSame(post, like.getPost());
        assertNotNull(like.getCreatedAt());
    }
}
