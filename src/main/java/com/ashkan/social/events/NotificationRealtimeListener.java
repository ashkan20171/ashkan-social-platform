package com.ashkan.social.events;

import com.ashkan.social.realtime.NotificationWebSocketHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationRealtimeListener {
    private final NotificationWebSocketHandler websocket;
    public NotificationRealtimeListener(NotificationWebSocketHandler websocket) { this.websocket = websocket; }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onNotificationCreated(NotificationCreatedEvent event) {
        websocket.publish(event.recipientId(), event.notification());
    }
}
