package com.ashkan.social.content;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ContentPublishingScheduler {
    private final ContentPlanningService content;
    public ContentPublishingScheduler(ContentPlanningService content) { this.content = content; }
    @Scheduled(fixedDelayString = "${ashkan.content.scheduler-delay-ms:30000}")
    public void publishDueContent() { content.publishDue(); }
}
