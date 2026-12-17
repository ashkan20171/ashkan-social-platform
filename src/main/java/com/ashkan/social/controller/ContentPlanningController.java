package com.ashkan.social.controller;

import com.ashkan.social.content.ContentPlanningService;
import com.ashkan.social.security.SessionGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/content-plans")
public class ContentPlanningController {
    public record ContentRequest(String content, String imageUrl, LocalDateTime scheduledAt) { }
    private final ContentPlanningService content;
    public ContentPlanningController(ContentPlanningService content) { this.content = content; }
    private Long user(HttpSession session) {
        Object id = session.getAttribute("userId");
        if (id == null) throw new IllegalArgumentException("Please sign in first");
        return (Long) id;
    }
    private Long mutateUser(HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME))) throw new IllegalArgumentException("Invalid security token");
        return user(session);
    }
    @GetMapping public ResponseEntity<?> list(HttpSession session) {
        try { return ResponseEntity.ok(Map.of("items", content.list(user(session)))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping public ResponseEntity<?> create(@RequestBody ContentRequest body, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(content.create(mutateUser(session, request), body.content(), body.imageUrl(), body.scheduledAt())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable Long id, @RequestBody ContentRequest body, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(content.update(mutateUser(session, request), id, body.content(), body.imageUrl(), body.scheduledAt())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/{id}/publish") public ResponseEntity<?> publish(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(content.publishNow(mutateUser(session, request), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/{id}") public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { content.delete(mutateUser(session, request), id); return ResponseEntity.ok(Map.of("deleted", true)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
}
