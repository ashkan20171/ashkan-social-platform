package com.ashkan.social.config;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter implements Filter {
    private static final int LIMIT = 120;
    private static final long WINDOW_SECONDS = 60;
    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private record Window(long started, int count) {}
    @Override public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest r=(HttpServletRequest)req; HttpServletResponse out=(HttpServletResponse)res;
        if(!r.getRequestURI().startsWith("/api/")){ chain.doFilter(req,res); return; }
        String key=r.getRemoteAddr(); long now=Instant.now().getEpochSecond();
        windows.compute(key,(k,w)-> w==null || now-w.started()>=WINDOW_SECONDS ? new Window(now,1) : new Window(w.started(),w.count()+1));
        Window w=windows.get(key);
        if(w.count()>LIMIT){ out.setStatus(429); out.setHeader("Retry-After","60"); out.setContentType("application/json"); out.getWriter().write("{\"message\":\"Too many requests\"}"); return; }
        chain.doFilter(req,res);
    }
}
