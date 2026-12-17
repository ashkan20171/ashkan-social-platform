package com.ashkan.social;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.model.Story;
import org.junit.jupiter.api.Test;
import java.time.Duration;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StoryLifecycleTest {
    @Test
    void storyExpiresAfterTwentyFourHours() {
        Story story = new Story(new AppUser("creator", "creator@example.test", "encoded", "Creator"),
                "/uploads/123e4567-e89b-12d3-a456-426614174000.jpg", "A moment");
        assertThat(Duration.between(story.getCreatedAt(), story.getExpiresAt()).toHours()).isEqualTo(24);
        assertThat(story.getMediaUrl()).startsWith("/uploads/");
    }

    @Test
    void audienceAndHighlightCanBeChangedSafely() {
        Story story = new Story(new AppUser("creator", "creator@example.test", "encoded", "Creator"),
                "/uploads/123e4567-e89b-12d3-a456-426614174000.jpg", "A moment");
        story.setAudience("FOLLOWERS");
        story.setHighlighted(true);
        assertThat(story.getAudience()).isEqualTo("FOLLOWERS");
        assertThat(story.isHighlighted()).isTrue();
        assertThatThrownBy(() -> story.setAudience("EVERYONE")).isInstanceOf(IllegalArgumentException.class);
    }
}
