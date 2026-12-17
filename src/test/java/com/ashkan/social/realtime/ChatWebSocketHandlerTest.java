package com.ashkan.social.realtime;

import com.ashkan.social.dto.ApiDtos.MessageView;
import com.ashkan.social.service.SocialService;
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

class ChatWebSocketHandlerTest {
    @Test
    void authenticatedMessageIsPersistedAndPushedToBothConnectedUsers() throws Exception {
        SocialService social = mock(SocialService.class);
        ChatWebSocketHandler handler = new ChatWebSocketHandler(social, new ObjectMapper().findAndRegisterModules());
        WebSocketSession sender = connectedSession(10L);
        WebSocketSession recipient = connectedSession(20L);
        handler.afterConnectionEstablished(sender);
        handler.afterConnectionEstablished(recipient);
        clearInvocations(sender, recipient);
        MessageView saved = new MessageView(99L, 10L, "sender", 20L, "hello", LocalDateTime.now(), null, null, false);
        when(social.sendMessage(10L, 20L, "hello")).thenReturn(saved);

        handler.handleTextMessage(sender, new TextMessage("{\"recipientId\":20,\"content\":\"hello\"}"));

        verify(social).sendMessage(10L, 20L, "hello");
        verify(sender).sendMessage(any(TextMessage.class));
        verify(recipient).sendMessage(any(TextMessage.class));
    }


    @Test
    void callOfferIsRelayedOnlyToTheTargetWithoutPersistingMediaSignaling() throws Exception {
        SocialService social = mock(SocialService.class);
        ChatWebSocketHandler handler = new ChatWebSocketHandler(social, new ObjectMapper().findAndRegisterModules());
        WebSocketSession caller = connectedSession(10L);
        WebSocketSession recipient = connectedSession(20L);
        WebSocketSession unrelated = connectedSession(30L);
        handler.afterConnectionEstablished(caller);
        handler.afterConnectionEstablished(recipient);
        handler.afterConnectionEstablished(unrelated);
        clearInvocations(caller, recipient, unrelated);
        when(social.user(20L)).thenReturn(mock(com.ashkan.social.model.AppUser.class));

        handler.handleTextMessage(caller, new TextMessage("""
                {"type":"call_signal","targetUserId":20,"signalType":"offer","payload":{"kind":"video","description":{"type":"offer","sdp":"v=0"}}}
                """));

        verify(social).user(20L);
        verify(recipient).sendMessage(any(TextMessage.class));
        verify(caller, never()).sendMessage(any(TextMessage.class));
        verify(unrelated, never()).sendMessage(any(TextMessage.class));
        verify(social, never()).sendMessage(any(), any(), any());
    }


    @Test
    void unrelatedUserCannotInjectHangupIntoAnotherUsersCall() throws Exception {
        SocialService social = mock(SocialService.class);
        ChatWebSocketHandler handler = new ChatWebSocketHandler(social, new ObjectMapper().findAndRegisterModules());
        WebSocketSession caller = connectedSession(10L);
        WebSocketSession recipient = connectedSession(20L);
        WebSocketSession attacker = connectedSession(30L);
        handler.afterConnectionEstablished(caller);
        handler.afterConnectionEstablished(recipient);
        handler.afterConnectionEstablished(attacker);
        clearInvocations(caller, recipient, attacker);
        when(social.user(20L)).thenReturn(mock(com.ashkan.social.model.AppUser.class));

        handler.handleTextMessage(caller, new TextMessage("""
                {"type":"call_signal","targetUserId":20,"signalType":"offer","payload":{"kind":"audio","description":{"type":"offer","sdp":"v=0"}}}
                """));
        handler.handleTextMessage(attacker, new TextMessage("""
                {"type":"call_signal","targetUserId":20,"signalType":"hangup","payload":{}}
                """));

        verify(recipient).sendMessage(any(TextMessage.class));
        verify(attacker).sendMessage(any(TextMessage.class)); // Server returns a scoped error to the attacker.
        verify(social).user(20L);
    }


    @Test
    void typingStateIsRelayedOnlyToTheSelectedConversationPeer() throws Exception {
        SocialService social = mock(SocialService.class);
        ChatWebSocketHandler handler = new ChatWebSocketHandler(social, new ObjectMapper().findAndRegisterModules());
        WebSocketSession sender = connectedSession(10L);
        WebSocketSession recipient = connectedSession(20L);
        WebSocketSession unrelated = connectedSession(30L);
        handler.afterConnectionEstablished(sender);
        handler.afterConnectionEstablished(recipient);
        handler.afterConnectionEstablished(unrelated);
        clearInvocations(sender, recipient, unrelated);
        when(social.user(20L)).thenReturn(mock(com.ashkan.social.model.AppUser.class));

        handler.handleTextMessage(sender, new TextMessage("{\"type\":\"typing\",\"recipientId\":20,\"typing\":true}"));

        verify(recipient).sendMessage(any(TextMessage.class));
        verify(sender, never()).sendMessage(any(TextMessage.class));
        verify(unrelated, never()).sendMessage(any(TextMessage.class));
    }

    private WebSocketSession connectedSession(Long userId) {
        WebSocketSession socket = mock(WebSocketSession.class);
        HttpSession http = mock(HttpSession.class);
        Map<String, Object> attributes = new HashMap<>();
        attributes.put(SessionHandshakeInterceptor.USER_ID, userId);
        attributes.put(SessionHandshakeInterceptor.HTTP_SESSION, http);
        when(socket.getAttributes()).thenReturn(attributes);
        when(socket.isOpen()).thenReturn(true);
        when(http.getAttribute("userId")).thenReturn(userId);
        return socket;
    }
}
