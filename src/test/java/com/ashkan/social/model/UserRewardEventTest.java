package com.ashkan.social.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UserRewardEventTest {
    @Test
    void rewardEventCapturesUniqueActivityAndGrantedPoints() {
        AppUser user = new AppUser("reward", "reward@example.test", "hashed", "Reward");
        UserRewardEvent event = new UserRewardEvent(user, "post:42", 5);
        assertSame(user, event.getUser());
        assertEquals("post:42", event.getEventKey());
        assertEquals(5, event.getPoints());
        assertNotNull(event.getCreatedAt());
    }
}
