package com.ashkan.social.realtime;

import com.ashkan.social.dto.ApiDtos.NotificationView;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {
    private final ObjectMapper mapper;
    private final Map<Long, Set<WebSocketSession>> sessionsByUser = new ConcurrentHashMap<>();

    public NotificationWebSocketHandler(ObjectMapper mapper) { this.mapper = mapper; }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = userId(session);
        if (userId == null || !isSessionValid(session, userId)) {
            closeQuietly(session, CloseStatus.NOT_ACCEPTABLE);
            return;
        }
        sessionsByUser.computeIfAbsent(userId, ignored -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void publish(Long userId, NotificationView notification) {
        Set<WebSocketSession> targets = sessionsByUser.get(userId);
        if (targets == null || targets.isEmpty()) return;
        try {
            String payload = mapper.writeValueAsString(Map.of("type", "notification", "data", notification));
            for (WebSocketSession target : targets) {
                if (!isSessionValid(target, userId)) {
                    closeQuietly(target, CloseStatus.NOT_ACCEPTABLE);
                    continue;
                }
                if (target.isOpen()) {
                    try { synchronized (target) { target.sendMessage(new TextMessage(payload)); } }
                    catch (IOException ex) { closeQuietly(target, CloseStatus.SERVER_ERROR); }
                }
            }
        } catch (IOException ignored) { }
    }


    @org.springframework.scheduling.annotation.Scheduled(fixedDelay = 30_000)
    public void closeExpiredSessions() {
        sessionsByUser.forEach((userId, sessions) -> {
            for (WebSocketSession socket : sessions) {
                if (!isSessionValid(socket, userId)) closeQuietly(socket, CloseStatus.NOT_ACCEPTABLE);
            }
            sessions.removeIf(socket -> !socket.isOpen());
            if (sessions.isEmpty()) sessionsByUser.remove(userId, sessions);
        });
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = userId(session);
        if (userId == null) return;
        Set<WebSocketSession> sessions = sessionsByUser.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            if (sessions.isEmpty()) sessionsByUser.remove(userId, sessions);
        }
    }

    private Long userId(WebSocketSession session) {
        Object value = session.getAttributes().get(SessionHandshakeInterceptor.USER_ID);
        return value instanceof Long id ? id : null;
    }

    private boolean isSessionValid(WebSocketSession socket, Long expectedUserId) {
        Object value = socket.getAttributes().get(SessionHandshakeInterceptor.HTTP_SESSION);
        if (!(value instanceof HttpSession session)) return false;
        try { return session.getAttribute("userId") instanceof Long id && id.equals(expectedUserId); }
        catch (IllegalStateException ex) { return false; }
    }

    private void closeQuietly(WebSocketSession session, CloseStatus status) {
        try { if (session.isOpen()) session.close(status); } catch (IOException ignored) { }
    }
}
