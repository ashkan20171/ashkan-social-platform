package com.ashkan.social.events;

import com.ashkan.social.dto.ApiDtos.NotificationView;

public record NotificationCreatedEvent(Long recipientId, NotificationView notification) { }
