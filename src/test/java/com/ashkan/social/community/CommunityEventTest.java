package com.ashkan.social.community;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.model.ChatGroup;
import com.ashkan.social.model.CommunityEvent;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class CommunityEventTest {
    @Test
    void eventCanBeCancelledWithoutLosingItsDetails() {
        AppUser owner = new AppUser("owner", "owner@example.test", "encoded", "Owner");
        ChatGroup group = new ChatGroup("Design Circle", "A design community", "GROUP", "PUBLIC", owner);
        LocalDateTime starts = LocalDateTime.now().plusDays(2);
        CommunityEvent event = new CommunityEvent(group, owner, "Design meetup", "Monthly meetup", starts, starts.plusHours(2));
        assertFalse(event.isCancelled());
        event.cancel();
        assertTrue(event.isCancelled());
        assertEquals("Design meetup", event.getTitle());
        assertEquals(starts, event.getStartsAt());
    }
}
