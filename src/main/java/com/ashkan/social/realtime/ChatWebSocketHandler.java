package com.ashkan.social.realtime;

import com.ashkan.social.dto.ApiDtos.MessageView;
import com.ashkan.social.service.SocialService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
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
public class ChatWebSocketHandler extends TextWebSocketHandler {
    private static final int MAX_FRAME_CHARS = 65_536;
    private final SocialService social;
    private final ObjectMapper mapper;
    private final Map<Long, Set<WebSocketSession>> sessionsByUser = new ConcurrentHashMap<>();
    private final Map<Long, Long> lastCallOfferNanos = new ConcurrentHashMap<>();
    private final Map<CallKey, Long> activeCallInitiators = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(SocialService social, ObjectMapper mapper) {
        this.social = social;
        this.mapper = mapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = userId(session);
        if (userId == null) {
            closeQuietly(session, CloseStatus.NOT_ACCEPTABLE);
            return;
        }
        Set<WebSocketSession> userSessions = sessionsByUser.computeIfAbsent(userId, ignored -> ConcurrentHashMap.newKeySet());
        boolean firstSession = userSessions.isEmpty();
        userSessions.add(session);
        if (firstSession) publishPresence(userId, true);
        sessionsByUser.forEach((onlineUserId, onlineSessions) -> {
            if (!onlineUserId.equals(userId) && onlineSessions.stream().anyMatch(WebSocketSession::isOpen)) {
                try {
                    sendToSession(session, mapper.writeValueAsString(Map.of(
                            "type", "presence", "userId", onlineUserId, "online", true,
                            "changedAt", java.time.Instant.now().toString())));
                } catch (IOException ignored) { }
            }
        });
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
        Long senderId = userId(session);
        if (senderId == null || !httpSessionIsValid(session)) {
            closeQuietly(session, CloseStatus.NOT_ACCEPTABLE);
            return;
        }
        if (message.getPayloadLength() > MAX_FRAME_CHARS) {
            sendError(session, "Message is too large");
            return;
        }
        try {
            IncomingMessage request = mapper.readValue(message.getPayload(), IncomingMessage.class);
            if ("call_signal".equals(request.type())) {
                relayCallSignal(senderId, request);
                return;
            }
            if ("typing".equals(request.type())) {
                if (request.recipientId() == null || request.recipientId().equals(senderId)) {
                    sendError(session, "A valid conversation recipient is required");
                    return;
                }
                social.validateDirectInteraction(senderId, request.recipientId());
                broadcast(request.recipientId(), mapper.writeValueAsString(Map.of(
                        "type", "typing", "senderId", senderId, "typing", Boolean.TRUE.equals(request.typing()))));
                return;
            }
            if ("read_receipt".equals(request.type())) {
                if (request.recipientId() == null || request.recipientId().equals(senderId)) {
                    sendError(session, "A valid conversation recipient is required");
                    return;
                }
                social.markConversationRead(senderId, request.recipientId());
                broadcast(request.recipientId(), mapper.writeValueAsString(Map.of(
                        "type", "read_receipt", "readerId", senderId)));
                return;
            }
            if ("group_message".equals(request.type())) {
                if (request.groupId() == null || request.content() == null) {
                    sendError(session, "Group and message are required");
                    return;
                }
                var saved = social.sendGroupMessage(senderId, request.groupId(), request.content());
                publishGroupEvent(request.groupId(), "group_message", saved);
                return;
            }
            if (request.recipientId() == null || request.content() == null) {
                sendError(session, "Recipient and message are required");
                return;
            }
            MessageView saved = social.sendMessage(senderId, request.recipientId(), request.content());
            String payload = mapper.writeValueAsString(Map.of("type", "message", "data", saved));
            broadcast(senderId, payload);
            broadcast(request.recipientId(), payload);
        } catch (IllegalArgumentException ex) {
            sendError(session, ex.getMessage() == null ? "Invalid message" : ex.getMessage());
        } catch (Exception ex) {
            sendError(session, "Message could not be sent");
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = userId(session);
        if (userId == null) return;
        Set<WebSocketSession> userSessions = sessionsByUser.get(userId);
        if (userSessions != null) {
            userSessions.remove(session);
            if (userSessions.isEmpty()) {
                sessionsByUser.remove(userId, userSessions);
                lastCallOfferNanos.remove(userId);
                cleanupCallsFor(userId);
                publishPresence(userId, false);
            }
        }
    }



    private void publishPresence(Long userId, boolean online) {
        try {
            String payload = mapper.writeValueAsString(Map.of(
                    "type", "presence", "userId", userId, "online", online,
                    "changedAt", java.time.Instant.now().toString()));
            sessionsByUser.forEach((connectedId, sessions) -> {
                if (!connectedId.equals(userId)) broadcast(connectedId, payload);
            });
        } catch (IOException ignored) { }
    }

    private void relayCallSignal(Long senderId, IncomingMessage request) throws IOException {
        Long targetId = request.targetUserId();
        String signalType = request.signalType();
        if (targetId == null || targetId.equals(senderId) || request.payload() == null
                || signalType == null || !Set.of("offer", "answer", "ice", "hangup", "reject").contains(signalType)) {
            sendErrorForCall(senderId, "Invalid call signal");
            return;
        }
        Set<WebSocketSession> targetSessions = sessionsByUser.get(targetId);
        if (targetSessions == null || targetSessions.stream().noneMatch(WebSocketSession::isOpen)) {
            sendErrorForCall(senderId, "Call recipient is offline");
            return;
        }

        CallKey key = CallKey.of(senderId, targetId);
        if ("offer".equals(signalType)) {
            try {
                social.user(targetId);
            } catch (IllegalArgumentException ex) {
                sendErrorForCall(senderId, "Call recipient not found");
                return;
            }
            long now = System.nanoTime();
            Long previous = lastCallOfferNanos.put(senderId, now);
            if (previous != null && now - previous < java.time.Duration.ofSeconds(15).toNanos()) {
                lastCallOfferNanos.put(senderId, previous);
                sendErrorForCall(senderId, "Please wait before starting another call");
                return;
            }
            if (activeCallInitiators.putIfAbsent(key, senderId) != null) {
                sendErrorForCall(senderId, "A call between these users is already active");
                return;
            }
        } else {
            Long initiator = activeCallInitiators.get(key);
            if (initiator == null
                    || ("answer".equals(signalType) && initiator.equals(senderId))
                    || ("reject".equals(signalType) && initiator.equals(senderId))) {
                sendErrorForCall(senderId, "No matching call session exists");
                return;
            }
        }

        String payload = mapper.writeValueAsString(Map.of(
                "type", "call_signal", "senderId", senderId,
                "signalType", signalType, "payload", request.payload()));
        broadcast(targetId, payload);
        if ("hangup".equals(signalType) || "reject".equals(signalType)) {
            activeCallInitiators.remove(key);
        }
    }

    private void cleanupCallsFor(Long disconnectedUserId) {
        activeCallInitiators.forEach((key, initiatorId) -> {
            if (key.contains(disconnectedUserId) && activeCallInitiators.remove(key, initiatorId)) {
                Long otherUserId = key.other(disconnectedUserId);
                try {
                    String payload = mapper.writeValueAsString(Map.of(
                            "type", "call_signal", "senderId", disconnectedUserId,
                            "signalType", "hangup", "payload", Map.of()));
                    broadcast(otherUserId, payload);
                } catch (IOException ignored) { }
            }
        });
    }

    private record CallKey(Long firstUserId, Long secondUserId) {
        static CallKey of(Long first, Long second) {
            return first < second ? new CallKey(first, second) : new CallKey(second, first);
        }
        boolean contains(Long userId) { return firstUserId.equals(userId) || secondUserId.equals(userId); }
        Long other(Long userId) { return firstUserId.equals(userId) ? secondUserId : firstUserId; }
    }

    private void sendErrorForCall(Long userId, String message) {
        Set<WebSocketSession> sessions = sessionsByUser.get(userId);
        if (sessions == null) return;
        for (WebSocketSession session : sessions) {
            try { sendError(session, message); } catch (IOException ignored) { }
        }
    }

    private void broadcast(Long userId, String payload) {
        Set<WebSocketSession> sessions = sessionsByUser.get(userId);
        if (sessions == null) return;
        for (WebSocketSession target : sessions) {
            if (!httpSessionIsValid(target)) {
                closeQuietly(target, CloseStatus.NOT_ACCEPTABLE);
                continue;
            }
            if (target.isOpen()) {
                try {
                    synchronized (target) { target.sendMessage(new TextMessage(payload)); }
                } catch (IOException ex) {
                    closeQuietly(target, CloseStatus.SERVER_ERROR);
                }
            }
        }
    }

    public void publishMessageChanged(Long firstUserId, Long secondUserId, String type, Object data) {
        try {
            String payload = mapper.writeValueAsString(Map.of("type", type, "data", data));
            broadcast(firstUserId, payload);
            if (!firstUserId.equals(secondUserId)) broadcast(secondUserId, payload);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not publish message update", ex);
        }
    }

    public void publishGroupEvent(Long groupId, String type, Object data) {
        try {
            String payload = mapper.writeValueAsString(Map.of("type", type, "data", data));
            for (Long memberId : social.groupMemberIds(groupId)) broadcast(memberId, payload);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not publish group event", ex);
        }
    }

    private void sendToSession(WebSocketSession session, String payload) throws IOException {
        synchronized (session) {
            if (session.isOpen() && httpSessionIsValid(session)) session.sendMessage(new TextMessage(payload));
        }
    }

    private void sendError(WebSocketSession session, String message) throws IOException {
        sendToSession(session, mapper.writeValueAsString(Map.of("type", "error", "message", message)));
    }

    private Long userId(WebSocketSession session) {
        Object value = session.getAttributes().get(SessionHandshakeInterceptor.USER_ID);
        return value instanceof Long id ? id : null;
    }

    private boolean httpSessionIsValid(WebSocketSession session) {
        Object value = session.getAttributes().get(SessionHandshakeInterceptor.HTTP_SESSION);
        if (!(value instanceof HttpSession httpSession)) return false;
        try { return userId(session).equals(httpSession.getAttribute("userId")); }
        catch (IllegalStateException ex) { return false; }
    }

    private void closeQuietly(WebSocketSession session, CloseStatus status) {
        try { if (session.isOpen()) session.close(status); } catch (IOException ignored) { }
    }

    public record IncomingMessage(String type, Long recipientId, Long groupId, String content,
                                  Long targetUserId, String signalType, JsonNode payload, Boolean typing) { }
}
