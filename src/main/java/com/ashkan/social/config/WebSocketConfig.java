package com.ashkan.social.config;

import com.ashkan.social.realtime.ChatWebSocketHandler;
import com.ashkan.social.realtime.SessionHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final ChatWebSocketHandler chatHandler;
    private final SessionHandshakeInterceptor handshakeInterceptor;
    private final com.ashkan.social.realtime.NotificationWebSocketHandler notificationHandler;

    public WebSocketConfig(ChatWebSocketHandler chatHandler, SessionHandshakeInterceptor handshakeInterceptor,
                           com.ashkan.social.realtime.NotificationWebSocketHandler notificationHandler) {
        this.chatHandler = chatHandler;
        this.handshakeInterceptor = handshakeInterceptor;
        this.notificationHandler = notificationHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(chatHandler, "/ws/chat")
                .addInterceptors(handshakeInterceptor)
                // SessionHandshakeInterceptor enforces same-host and same-port origins.
                .setAllowedOriginPatterns("*");
        registry.addHandler(notificationHandler, "/ws/notifications")
                .addInterceptors(handshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }
}
