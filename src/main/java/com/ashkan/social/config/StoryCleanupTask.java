package com.ashkan.social.config;

import com.ashkan.social.service.SocialService;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class StoryCleanupTask {
    private final SocialService social;
    public StoryCleanupTask(SocialService social) { this.social = social; }

    @Scheduled(cron = "0 20 3 * * *")
    public void removeExpiredStories() { social.purgeExpiredStories(); }
}
