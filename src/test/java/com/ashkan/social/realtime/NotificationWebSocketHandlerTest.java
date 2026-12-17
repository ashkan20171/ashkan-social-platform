package com.ashkan.social.realtime;

import com.ashkan.social.dto.ApiDtos.NotificationView;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class NotificationWebSocketHandlerTest {
    @Test void publishesOnlyToTheRecipientSession() throws Exception {
        ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();
        NotificationWebSocketHandler handler = new NotificationWebSocketHandler(mapper);
        HttpSession httpSession = mock(HttpSession.class);
        when(httpSession.getAttribute("userId")).thenReturn(42L);
        WebSocketSession socket = mock(WebSocketSession.class);
        when(socket.getAttributes()).thenReturn(new HashMap<>(Map.of(
                SessionHandshakeInterceptor.USER_ID, 42L,
                SessionHandshakeInterceptor.HTTP_SESSION, httpSession)));
        when(socket.isOpen()).thenReturn(true);
        handler.afterConnectionEstablished(socket);

        handler.publish(42L, new NotificationView(5L, "LIKE", "liked your post", "alice", LocalDateTime.now(), false));

        verify(socket).sendMessage(any(TextMessage.class));
    }

    @Test void ignoresNotificationsWhenRecipientIsNotConnected() {
        NotificationWebSocketHandler handler = new NotificationWebSocketHandler(new ObjectMapper());
        handler.publish(99L, new NotificationView(5L, "LIKE", "liked your post", "alice", LocalDateTime.now(), false));
    }
}
