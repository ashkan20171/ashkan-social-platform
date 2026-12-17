package com.ashkan.social.controller;

import com.ashkan.social.model.Post;
import com.ashkan.social.model.SavedCollection;
import com.ashkan.social.repository.PostRepository;
import com.ashkan.social.repository.SavedCollectionRepository;
import com.ashkan.social.security.SessionGuard;
import com.ashkan.social.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/saved/collections")
public class SavedCollectionsController {
    private final SavedCollectionRepository collections;
    private final UserRepository users;
    private final PostRepository posts;
    public SavedCollectionsController(SavedCollectionRepository collections, UserRepository users, PostRepository posts) {
        this.collections = collections; this.users = users; this.posts = posts;
    }
    private Long userId(HttpSession session) {
        Object id = session.getAttribute("userId");
        if (!(id instanceof Long value)) throw new IllegalArgumentException("Please sign in first");
        return value;
    }
    private Long mutationUser(HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME))) throw new IllegalArgumentException("Invalid security token. Refresh the page and try again.");
        return userId(session);
    }
    private SavedCollection owned(Long id, Long owner) {
        return collections.findByIdAndOwnerId(id, owner).orElseThrow(() -> new IllegalArgumentException("Collection not found"));
    }
    private Map<String,Object> view(SavedCollection c) {
        List<Map<String,Object>> items = c.getPosts().stream().sorted(Comparator.comparing(Post::getCreatedAt).reversed()).map(p -> {
            Map<String,Object> author = new LinkedHashMap<>(); author.put("id", p.getAuthor().getId()); author.put("username", p.getAuthor().getUsername()); author.put("displayName", p.getAuthor().getDisplayName()); author.put("avatarUrl", p.getAuthor().getAvatarUrl());
            Map<String,Object> item = new LinkedHashMap<>(); item.put("id", p.getId()); item.put("content", p.getContent()); item.put("imageUrl", p.getImageUrl()); item.put("createdAt", p.getCreatedAt()); item.put("author", author); return item;
        }).toList();
        Map<String,Object> result = new LinkedHashMap<>(); result.put("id", c.getId()); result.put("name", c.getName()); result.put("private", c.isPrivate()); result.put("createdAt", c.getCreatedAt()); result.put("updatedAt", c.getUpdatedAt()); result.put("postCount", items.size()); result.put("posts", items); return result;
    }
    @GetMapping @Transactional(readOnly = true)
    public ResponseEntity<?> list(HttpSession session) {
        try { return ResponseEntity.ok(collections.findByOwnerIdOrderByUpdatedAtDesc(userId(session)).stream().map(this::view).toList()); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping @Transactional
    public ResponseEntity<?> create(@RequestBody Map<String,Object> body, HttpSession session, HttpServletRequest request) {
        try {
            Long uid = mutationUser(session, request); String name = Objects.toString(body.get("name"), "").trim();
            if (name.isBlank() || name.length() > 60) throw new IllegalArgumentException("Collection name must contain 1 to 60 characters");
            if (collections.existsByOwnerIdAndNameIgnoreCase(uid, name)) throw new IllegalArgumentException("A collection with this name already exists");
            SavedCollection c = new SavedCollection(users.findById(uid).orElseThrow(), name); c.setPrivate(!Boolean.FALSE.equals(body.get("private"))); return ResponseEntity.ok(view(collections.save(c)));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/{id}") @Transactional
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String,Object> body, HttpSession session, HttpServletRequest request) {
        try {
            Long uid = mutationUser(session, request); SavedCollection c = owned(id, uid);
            if (body.containsKey("name")) { String name = Objects.toString(body.get("name"), "").trim(); if (name.isBlank() || name.length() > 60) throw new IllegalArgumentException("Invalid collection name"); if (collections.existsByOwnerIdAndNameIgnoreCaseAndIdNot(uid, name, id)) throw new IllegalArgumentException("A collection with this name already exists"); c.rename(name); }
            if (body.containsKey("private")) c.setPrivate(Boolean.TRUE.equals(body.get("private")));
            return ResponseEntity.ok(view(c));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/{id}") @Transactional
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { Long uid = mutationUser(session, request); collections.delete(owned(id, uid)); return ResponseEntity.ok(Map.of("deleted", true)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/{id}/posts/{postId}") @Transactional
    public ResponseEntity<?> addPost(@PathVariable Long id, @PathVariable Long postId, HttpSession session, HttpServletRequest request) {
        try { Long uid = mutationUser(session, request); SavedCollection c = owned(id, uid); Post p = posts.findById(postId).orElseThrow(() -> new IllegalArgumentException("Post not found")); c.addPost(p); return ResponseEntity.ok(view(c)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/{id}/posts/{postId}") @Transactional
    public ResponseEntity<?> removePost(@PathVariable Long id, @PathVariable Long postId, HttpSession session, HttpServletRequest request) {
        try { Long uid = mutationUser(session, request); SavedCollection c = owned(id, uid); posts.findById(postId).ifPresent(c::removePost); return ResponseEntity.ok(view(c)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
}
