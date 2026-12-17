package com.ashkan.social;

import com.ashkan.social.model.ContentPlan;
import com.ashkan.social.model.AppUser;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class ContentPlanLifecycleTest {
    private ContentPlan draft() {
        AppUser user = new AppUser("planner", "planner@example.test", "encoded-password", "Planner");
        return new ContentPlan(user, "A planned post", null);
    }
    @Test void newContentStartsAsDraft() {
        assertEquals(ContentPlan.Status.DRAFT, draft().getStatus());
    }
    @Test void schedulingAndPublishingMoveThroughExpectedStates() {
        ContentPlan plan = draft();
        plan.schedule(LocalDateTime.now().plusHours(1));
        assertEquals(ContentPlan.Status.SCHEDULED, plan.getStatus());
        assertNotNull(plan.getScheduledAt());
        plan.markPublished(42L);
        assertEquals(ContentPlan.Status.PUBLISHED, plan.getStatus());
        assertEquals(42L, plan.getPublishedPostId());
        assertNull(plan.getScheduledAt());
    }
    @Test void publishedContentCannotReturnToDraft() {
        ContentPlan plan = draft();
        plan.markPublished(7L);
        assertThrows(IllegalStateException.class, plan::saveDraft);
        assertThrows(IllegalStateException.class, () -> plan.edit("Changed", null));
    }
}
