package com.ashkan.social.dto;

import java.time.LocalDateTime;

public record StoryView(Long id, String mediaUrl, String caption, LocalDateTime createdAt,
                        LocalDateTime expiresAt, Long authorId, String authorUsername,
                        String authorDisplayName, long viewCount, String audience, boolean highlighted, long reactionCount) {}
