package com.ashkan.social.realtime;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.net.URI;
import java.util.Map;

@Component
public class SessionHandshakeInterceptor implements HandshakeInterceptor {
    static final String USER_ID = "ashkan.userId";
    static final String HTTP_SESSION = "ashkan.httpSession";

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        if (!(request instanceof ServletServerHttpRequest servletRequest)) return false;
        HttpSession session = servletRequest.getServletRequest().getSession(false);
        if (session == null) return false;
        Object userId = session.getAttribute("userId");
        if (!(userId instanceof Long)) return false;

        // WebSocket upgrades must originate from the same host as the application.
        String origin = request.getHeaders().getOrigin();
        URI originUri;
        try {
            if (origin == null) return false;
            originUri = URI.create(origin);
        } catch (IllegalArgumentException ex) {
            return false;
        }
        String requestHost = request.getURI().getHost();
        int originPort = originUri.getPort() >= 0 ? originUri.getPort()
                : ("https".equalsIgnoreCase(originUri.getScheme()) ? 443 : 80);
        URI requestUri = request.getURI();
        int requestPort = requestUri.getPort() >= 0 ? requestUri.getPort()
                : ("https".equalsIgnoreCase(requestUri.getScheme()) ? 443 : 80);
        if (originUri.getHost() == null || requestHost == null
                || !originUri.getHost().equalsIgnoreCase(requestHost)
                || originPort != requestPort
                || originUri.getScheme() == null
                || !java.util.Set.of("http", "https").contains(originUri.getScheme().toLowerCase())
                || originUri.getRawUserInfo() != null
                || originUri.getRawQuery() != null
                || originUri.getRawFragment() != null
                || (originUri.getRawPath() != null && !originUri.getRawPath().isEmpty()
                    && !"/".equals(originUri.getRawPath()))) return false;

        attributes.put(USER_ID, userId);
        attributes.put(HTTP_SESSION, session);
        return true;
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) { }
}
