package com.ashkan.social;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.model.Poll;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class PollModelTest {
    @Test void pollKeepsOptionsImmutableAndPreservesOrder() {
        AppUser owner = new AppUser("poll_owner", "poll@example.test", "encoded", "Poll Owner");
        Poll poll = new Poll(owner, "Which feature next?", List.of("Messaging", "Groups"), "PUBLIC", null);
        assertEquals(List.of("Messaging", "Groups"), poll.getOptions());
        assertThrows(UnsupportedOperationException.class, () -> poll.getOptions().add("Stories"));
        assertEquals("PUBLIC", poll.getVisibility());
        assertFalse(poll.isExpired());
    }
}
