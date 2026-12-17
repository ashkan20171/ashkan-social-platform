package com.ashkan.social.controller;

import com.ashkan.social.dto.ApiDtos.*;
import com.ashkan.social.model.AppUser;
import com.ashkan.social.service.SocialService;
import com.ashkan.social.security.SessionGuard;
import com.ashkan.social.service.MediaStorageService;
import com.ashkan.social.realtime.ChatWebSocketHandler;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Value;

@RestController
@RequestMapping("/api")
public class SocialController {
    private final SocialService social;
    private final MediaStorageService mediaStorage;
    private final ChatWebSocketHandler chatWebSocketHandler;
    @Value("${ashkan.webrtc.stun-url:stun:stun.l.google.com:19302}") private String stunUrl;
    @Value("${ashkan.webrtc.turn-url:}") private String turnUrl;
    @Value("${ashkan.webrtc.turn-username:}") private String turnUsername;
    @Value("${ashkan.webrtc.turn-credential:}") private String turnCredential;
    public SocialController(SocialService social, MediaStorageService mediaStorage, ChatWebSocketHandler chatWebSocketHandler) { this.social = social; this.mediaStorage = mediaStorage; this.chatWebSocketHandler = chatWebSocketHandler; }

    private Long current(HttpSession session) {
        Object id = session.getAttribute("userId");
        if (id == null) throw new IllegalArgumentException("Please sign in first");
        return (Long) id;
    }

    private Long currentForMutation(HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME)))
            throw new IllegalArgumentException("Invalid security token. Refresh the page and try again.");
        return current(session);
    }

    @GetMapping("/call-config") public ResponseEntity<?> callConfig(HttpSession session) {
        try { current(session); } catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", "Please sign in first")); }
        List<Map<String, Object>> servers = new ArrayList<>();
        if (stunUrl != null && !stunUrl.isBlank()) servers.add(Map.of("urls", stunUrl.trim()));
        if (turnUrl != null && !turnUrl.isBlank() && turnUsername != null && !turnUsername.isBlank()
                && turnCredential != null && !turnCredential.isBlank()) {
            servers.add(Map.of("urls", turnUrl.trim(), "username", turnUsername.trim(), "credential", turnCredential));
        }
        return ResponseEntity.ok(Map.of("iceServers", servers));
    }
    @GetMapping("/health") public Map<String, String> health() { return Map.of("status", "ok", "application", "Ashkan Social", "version", "38.0.0"); }
    @GetMapping("/feed") public Object feed(
            @RequestParam(defaultValue = "FOR_YOU") String mode,
            @RequestParam(required = false) Long before,
            @RequestParam(defaultValue = "20") int size, HttpSession session) {
        Object id = session.getAttribute("userId");
        try { return social.feedPage(id == null ? null : (Long) id, mode, before, size); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts") public ResponseEntity<?> post(@RequestBody CreatePost req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.createPost(currentForMutation(session, request), req.content(), req.imageUrl())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/account/posts/drafts") public ResponseEntity<?> drafts(HttpSession session) {
        try { return ResponseEntity.ok(social.drafts(current(session))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/account/posts/trash") public ResponseEntity<?> trash(HttpSession session) {
        try { return ResponseEntity.ok(social.trash(current(session))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/drafts") public ResponseEntity<?> createDraft(@RequestBody CreatePost req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.createDraft(currentForMutation(session, request), req.content(), req.imageUrl())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/posts/{id}") public ResponseEntity<?> updatePost(@PathVariable Long id, @RequestBody UpdatePost req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.updatePost(currentForMutation(session, request), id, req.content(), req.imageUrl())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/posts/{id}") public ResponseEntity<?> deletePost(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.deletePost(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("message", "Post moved to trash")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/{id}/restore") public ResponseEntity<?> restorePost(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.restorePost(currentForMutation(session, request), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/{id}/publish") public ResponseEntity<?> publishDraft(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.publishDraft(currentForMutation(session, request), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/{id}/pin") public ResponseEntity<?> pinPost(@PathVariable Long id, @RequestBody PinPost req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.pinPost(currentForMutation(session, request), id, req.pinned())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/{id}/repost") public ResponseEntity<?> repost(@PathVariable Long id, @RequestBody(required = false) CreateRepost req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.repost(currentForMutation(session, request), id, req == null ? null : req.content())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/posts/{id}/likes") public ResponseEntity<?> postLikes(@PathVariable Long id, HttpSession session) {
        try { current(session); return ResponseEntity.ok(social.postLikes(id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/posts/{id}/reposts") public ResponseEntity<?> postReposts(@PathVariable Long id, HttpSession session) {
        try { current(session); return ResponseEntity.ok(social.postReposts(id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/{id}/like") public ResponseEntity<?> like(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(Map.of("liked", social.toggleLike(currentForMutation(session, request), id))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/posts/{id}/comments") public ResponseEntity<?> comments(@PathVariable Long id, HttpSession session) {
        try { Object viewer = session.getAttribute("userId"); return ResponseEntity.ok(social.postComments(viewer == null ? null : (Long) viewer, id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/{id}/comments") public ResponseEntity<?> comment(@PathVariable Long id, @RequestBody CreateComment req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.comment(currentForMutation(session, request), id, req.content(), req.parentId())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/comments/{id}") public ResponseEntity<?> updateComment(@PathVariable Long id, @RequestBody UpdateComment req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.updateComment(currentForMutation(session, request), id, req.content())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/comments/{id}") public ResponseEntity<?> deleteComment(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.deleteComment(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("message", "Comment deleted")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/comments/{id}/reactions") public ResponseEntity<?> reactToComment(@PathVariable Long id, @RequestBody CreateCommentReaction req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.toggleCommentReaction(currentForMutation(session, request), id, req.type())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/posts/{id}/report") public ResponseEntity<?> report(@PathVariable Long id, @RequestBody CreateReport req, HttpSession session, HttpServletRequest request) {
        try { social.reportPost(currentForMutation(session, request), id, req.reason()); return ResponseEntity.ok(Map.of("message", "Report submitted for review")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping(value = "/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadMedia(@RequestParam("file") MultipartFile file, HttpSession session, HttpServletRequest request) {
        try { currentForMutation(session, request); return ResponseEntity.ok(Map.of("url", mediaStorage.store(file))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
        catch (IllegalStateException e) { return ResponseEntity.internalServerError().body(Map.of("error", "Upload failed")); }
    }
    @GetMapping("/stories") public Object stories(HttpSession session) { try { return social.activeStories(current(session)); } catch (IllegalArgumentException e) { return java.util.List.of(); } }
    @PostMapping("/stories") public ResponseEntity<?> createStory(@RequestBody CreateStory req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.createStory(currentForMutation(session, request), req.mediaUrl(), req.caption())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/stories/{id}/view") public ResponseEntity<?> viewStory(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.registerStoryView(currentForMutation(session, request), id));}
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/stories/archive") public ResponseEntity<?> storyArchive(HttpSession session) {
        try { return ResponseEntity.ok(social.storyArchive(current(session))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/stories/{id}/viewers") public ResponseEntity<?> storyViewers(@PathVariable Long id, HttpSession session) {
        try { return ResponseEntity.ok(social.storyViewers(current(session), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/stories/{id}/reaction") public ResponseEntity<?> reactToStory(@PathVariable Long id, @RequestBody Map<String,String> body, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.reactToStory(currentForMutation(session, request), id, body.get("reaction"))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/stories/{id}/reply") public ResponseEntity<?> replyToStory(@PathVariable Long id, @RequestBody Map<String,String> body, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.replyToStory(currentForMutation(session, request), id, body.get("content"))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/stories/{id}/audience") public ResponseEntity<?> setStoryAudience(@PathVariable Long id, @RequestBody Map<String,String> body, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.setStoryAudience(currentForMutation(session, request), id, body.get("audience"))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/stories/{id}/highlight") public ResponseEntity<?> setStoryHighlight(@PathVariable Long id, @RequestBody Map<String,Boolean> body, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.setStoryHighlight(currentForMutation(session, request), id, Boolean.TRUE.equals(body.get("highlighted")))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/stories/highlights/{userId}") public ResponseEntity<?> storyHighlights(@PathVariable Long userId, HttpSession session) {
        Object viewer = session.getAttribute("userId");
        try { return ResponseEntity.ok(social.storyHighlights(userId, viewer == null ? null : (Long) viewer)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(404).body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/stories/{id}") public ResponseEntity<?> deleteStory(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.deleteStory(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("message", "Story deleted")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/gamification/me") public ResponseEntity<?> gamificationMe(HttpSession session) {
        try { return ResponseEntity.ok(social.gamificationSummary(current(session))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/gamification/leaderboard") public ResponseEntity<?> gamificationLeaderboard(HttpSession session) {
        try { current(session); return ResponseEntity.ok(social.gamificationLeaderboard()); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/people") public Object people() { return social.people(); }
    @GetMapping("/recommendations/people") public ResponseEntity<?> recommendedPeople(HttpSession session) {
        try { return ResponseEntity.ok(social.recommendedPeople(current(session))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/profile") public ResponseEntity<?> updateProfile(@RequestBody UpdateProfile req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.updateProfile(currentForMutation(session, request), req)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/users/{username}") public ResponseEntity<?> profile(@PathVariable String username, HttpSession session) {
        Object id = session.getAttribute("userId");
        try { return ResponseEntity.ok(social.profile(username, id == null ? null : (Long) id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(404).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/users/{username}/followers") public ResponseEntity<?> profileFollowers(@PathVariable String username) {
        try { return ResponseEntity.ok(social.profileFollowers(username)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(404).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/users/{username}/following") public ResponseEntity<?> profileFollowing(@PathVariable String username) {
        try { return ResponseEntity.ok(social.profileFollowing(username)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(404).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/users/{username}/media") public ResponseEntity<?> profileMedia(@PathVariable String username, HttpSession session) {
        Object id = session.getAttribute("userId");
        try { return ResponseEntity.ok(social.profileMedia(username, id == null ? null : (Long) id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(404).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/discover") public ResponseEntity<?> discover(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "ALL") String type,
            @RequestParam(defaultValue = "RECENT") String sort, HttpSession session) {
        Object id = session.getAttribute("userId");
        try { return ResponseEntity.ok(social.discover(q, type, sort, id == null ? null : (Long) id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @GetMapping("/search") public ResponseEntity<?> search(@RequestParam("q") String query, HttpSession session) {
        Object id = session.getAttribute("userId");
        try { return ResponseEntity.ok(social.search(query, id == null ? null : (Long) id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/people/{id}/follow") public ResponseEntity<?> follow(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.toggleFollow(currentForMutation(session, request), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/people/{id}/follow-request") public ResponseEntity<?> cancelFollowRequestToUser(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.cancelFollowRequestToUser(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("status", "CANCELED")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/account/relationships/{type}") public ResponseEntity<?> relationshipUsers(@PathVariable String type, HttpSession session) {
        try { return ResponseEntity.ok(social.relationshipUsers(current(session), type.toUpperCase(java.util.Locale.ROOT))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/people/{id}/relationship") public ResponseEntity<?> relationshipStatus(@PathVariable Long id, HttpSession session) {
        try { return ResponseEntity.ok(social.relationshipStatus(current(session), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/people/{id}/block") public ResponseEntity<?> blockUser(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.blockUser(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("blocked", true)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/people/{id}/block") public ResponseEntity<?> unblockUser(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.unblockUser(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("blocked", false)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/people/{id}/restrict") public ResponseEntity<?> restrictUser(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.restrictUser(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("restricted", true)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/people/{id}/restrict") public ResponseEntity<?> unrestrictUser(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.unrestrictUser(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("restricted", false)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @GetMapping("/account/privacy") public ResponseEntity<?> privacy(HttpSession session) {
        try { return ResponseEntity.ok(Map.of("profileVisibility", social.profileVisibility(current(session)))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/account/privacy") public ResponseEntity<?> updatePrivacy(@RequestBody PrivacySettings req, HttpSession session, HttpServletRequest request) {
        try { Long id = currentForMutation(session, request); social.updateProfileVisibility(id, req.profileVisibility()); return ResponseEntity.ok(Map.of("profileVisibility", social.profileVisibility(id))); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/account/follow-requests") public ResponseEntity<?> incomingFollowRequests(HttpSession session) {
        try { return ResponseEntity.ok(social.incomingFollowRequests(current(session))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/follow-requests/{id}/accept") public ResponseEntity<?> acceptFollowRequest(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.decideFollowRequest(currentForMutation(session, request), id, true); return ResponseEntity.ok(Map.of("status", "ACCEPTED")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/follow-requests/{id}/reject") public ResponseEntity<?> rejectFollowRequest(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.decideFollowRequest(currentForMutation(session, request), id, false); return ResponseEntity.ok(Map.of("status", "REJECTED")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/follow-requests/{id}") public ResponseEntity<?> cancelFollowRequest(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.cancelFollowRequest(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("status", "CANCELED")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/messages/{userId}") public ResponseEntity<?> conversation(@PathVariable Long userId, HttpSession session) {
        try { return ResponseEntity.ok(social.conversation(current(session), userId)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/messages/{userId}") public ResponseEntity<?> sendMessage(@PathVariable Long userId, @RequestBody CreateMessage req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.sendMessage(currentForMutation(session, request), userId, req.content())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/messages/item/{messageId}") public ResponseEntity<?> updateMessage(@PathVariable Long messageId, @RequestBody UpdateMessage req, HttpSession session, HttpServletRequest request) {
        try {
            MessageView updated = social.updateMessage(currentForMutation(session, request), messageId, req.content());
            chatWebSocketHandler.publishMessageChanged(updated.senderId(), updated.recipientId(), "message_updated", updated);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/messages/item/{messageId}") public ResponseEntity<?> deleteMessage(@PathVariable Long messageId, HttpSession session, HttpServletRequest request) {
        try {
            Long actor = currentForMutation(session, request);
            MessageView deleted = social.deleteMessage(actor, messageId);
            chatWebSocketHandler.publishMessageChanged(deleted.senderId(), deleted.recipientId(), "message_deleted", deleted);
            return ResponseEntity.ok(Map.of("deleted", true));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/messages/{userId}/read") public ResponseEntity<?> markConversationRead(@PathVariable Long userId, HttpSession session, HttpServletRequest request) {
        try { int updated = social.markConversationRead(currentForMutation(session, request), userId); return ResponseEntity.ok(Map.of("updated", updated)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/groups") public ResponseEntity<?> groups(HttpSession session) {
        Object id = session.getAttribute("userId");
        return ResponseEntity.ok(social.groups(id == null ? null : (Long) id));
    }
    @PostMapping("/groups") public ResponseEntity<?> createGroup(@RequestBody CreateGroup req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.createGroup(currentForMutation(session, request), req.name(), req.description(), req.kind(), req.visibility())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/groups/{id}/join") public ResponseEntity<?> joinGroup(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try {
            var result = social.joinGroup(currentForMutation(session, request), id);
            return ResponseEntity.ok(Map.of("group", result, "joined", result.joined(), "requestSubmitted", !result.joined() && "PRIVATE".equals(result.visibility())));
        }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/groups/{id}/join-requests") public ResponseEntity<?> pendingGroupRequests(@PathVariable Long id, HttpSession session) {
        try { return ResponseEntity.ok(social.pendingGroupRequests(current(session), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/groups/{id}/join-requests/{requestId}/{decision}") public ResponseEntity<?> decideGroupRequest(@PathVariable Long id, @PathVariable Long requestId, @PathVariable String decision, HttpSession session, HttpServletRequest request) {
        try {
            Long actor = currentForMutation(session, request);
            if (!List.of("approve", "reject").contains(decision.toLowerCase())) throw new IllegalArgumentException("Invalid decision");
            social.decideGroupRequest(actor, id, requestId, "approve".equalsIgnoreCase(decision));
            return ResponseEntity.ok(Map.of("updated", true));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/groups/{id}/members") public ResponseEntity<?> inviteGroupMember(@PathVariable Long id, @RequestBody InviteMember req, HttpSession session, HttpServletRequest request) {
        try { return ResponseEntity.ok(social.inviteGroupMember(currentForMutation(session, request), id, req.username())); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/groups/{id}/members/{userId}") public ResponseEntity<?> removeGroupMember(@PathVariable Long id, @PathVariable Long userId, HttpSession session, HttpServletRequest request) {
        try { social.removeGroupMember(currentForMutation(session, request), id, userId); return ResponseEntity.ok(Map.of("message", "Member removed")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/groups/{id}/members") public ResponseEntity<?> groupMembers(@PathVariable Long id, HttpSession session) {
        try { return ResponseEntity.ok(social.groupMembers(current(session), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/groups/{id}/members/{userId}/role") public ResponseEntity<?> updateGroupMemberRole(@PathVariable Long id, @PathVariable Long userId, @RequestBody Map<String,String> body, HttpSession session, HttpServletRequest request) {
        try { social.updateGroupMemberRole(currentForMutation(session, request), id, userId, body.get("role")); return ResponseEntity.ok(Map.of("updated", true)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/groups/{groupId}/messages/{messageId}/pin") public ResponseEntity<?> pinGroupMessage(@PathVariable Long groupId, @PathVariable Long messageId, @RequestBody Map<String,Boolean> body, HttpSession session, HttpServletRequest request) {
        try { var result = social.pinGroupMessage(currentForMutation(session, request), groupId, messageId, Boolean.TRUE.equals(body.get("pinned"))); chatWebSocketHandler.publishGroupEvent(groupId, "group_message_updated", result); return ResponseEntity.ok(result); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/groups/{id}/leave") public ResponseEntity<?> leaveGroup(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.leaveGroup(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("message", "You left the community")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/groups/{id}/messages") public ResponseEntity<?> groupMessages(@PathVariable Long id, HttpSession session) {
        try { return ResponseEntity.ok(social.groupConversation(current(session), id)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/groups/{id}/messages") public ResponseEntity<?> sendGroupMessage(@PathVariable Long id, @RequestBody CreateMessage req, HttpSession session, HttpServletRequest request) {
        try { var saved = social.sendGroupMessage(currentForMutation(session, request), id, req.content()); chatWebSocketHandler.publishGroupEvent(id, "group_message", saved); return ResponseEntity.ok(saved); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/groups/{groupId}/messages/{messageId}") public ResponseEntity<?> editGroupMessage(@PathVariable Long groupId, @PathVariable Long messageId, @RequestBody CreateMessage req, HttpSession session, HttpServletRequest request) {
        try { var updated = social.editGroupMessage(currentForMutation(session, request), groupId, messageId, req.content()); chatWebSocketHandler.publishGroupEvent(groupId, "group_message_updated", updated); return ResponseEntity.ok(updated); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/groups/{groupId}/messages/{messageId}") public ResponseEntity<?> deleteGroupMessage(@PathVariable Long groupId, @PathVariable Long messageId, HttpSession session, HttpServletRequest request) {
        try { var deleted = social.deleteGroupMessage(currentForMutation(session, request), groupId, messageId); chatWebSocketHandler.publishGroupEvent(groupId, "group_message_updated", deleted); return ResponseEntity.ok(Map.of("message", "Message deleted")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/notifications") public ResponseEntity<?> notifications(HttpSession session) {
        try { Long id = current(session); return ResponseEntity.ok(Map.of("items", social.notifications(id), "unread", social.unreadNotificationCount(id))); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/notifications/read") public ResponseEntity<?> markRead(HttpSession session, HttpServletRequest request) {
        try { social.markNotificationsRead(currentForMutation(session, request)); return ResponseEntity.ok(Map.of("message", "Notifications marked as read")); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/notifications/{id}/read") public ResponseEntity<?> markOneNotificationRead(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.markNotificationRead(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("message", "Notification marked as read")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/notifications/{id}") public ResponseEntity<?> deleteNotification(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try { social.deleteNotification(currentForMutation(session, request), id); return ResponseEntity.ok(Map.of("message", "Notification deleted")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/notifications") public ResponseEntity<?> clearNotifications(HttpSession session, HttpServletRequest request) {
        try { social.clearNotifications(currentForMutation(session, request)); return ResponseEntity.ok(Map.of("message", "Notifications cleared")); }
        catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/notifications/preferences") public ResponseEntity<?> notificationPreferences(HttpSession session) {
        try {
            var p = social.notificationPreference(current(session));
            return ResponseEntity.ok(Map.of("likes", p.isLikesEnabled(), "comments", p.isCommentsEnabled(), "follows", p.isFollowsEnabled(), "messages", p.isMessagesEnabled(), "other", p.isOtherEnabled()));
        } catch (IllegalArgumentException e) { return ResponseEntity.status(401).body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/notifications/preferences") public ResponseEntity<?> updateNotificationPreferences(@RequestBody Map<String, Boolean> body, HttpSession session, HttpServletRequest request) {
        try {
            currentForMutation(session, request);
            var p = social.updateNotificationPreference(current(session), Boolean.TRUE.equals(body.get("likes")), Boolean.TRUE.equals(body.get("comments")), Boolean.TRUE.equals(body.get("follows")), Boolean.TRUE.equals(body.get("messages")), Boolean.TRUE.equals(body.get("other")));
            return ResponseEntity.ok(Map.of("likes", p.isLikesEnabled(), "comments", p.isCommentsEnabled(), "follows", p.isFollowsEnabled(), "messages", p.isMessagesEnabled(), "other", p.isOtherEnabled()));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/admin/metrics") public ResponseEntity<?> metrics(HttpSession session) {
        return requireAdmin(session) == null ? ResponseEntity.status(403).body(Map.of("error", "Administrator access required")) : ResponseEntity.ok(social.adminMetrics());
    }
    @GetMapping("/admin/users") public ResponseEntity<?> adminUsers(HttpSession session) {
        return requireAdmin(session) == null
                ? ResponseEntity.status(403).body(Map.of("error", "Administrator access required"))
                : ResponseEntity.ok(social.adminUsers());
    }
    @GetMapping("/admin/audit-logs") public ResponseEntity<?> auditLogs(HttpSession session) {
        return requireAdmin(session) == null ? ResponseEntity.status(403).body(Map.of("error", "Administrator access required")) : ResponseEntity.ok(social.adminAuditLogs());
    }
    @PutMapping("/admin/users/{id}/status") public ResponseEntity<?> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Object> body, HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME))) return ResponseEntity.status(403).body(Map.of("error", "Invalid security token"));
        AppUser admin = requireAdmin(session); if (admin == null) return ResponseEntity.status(403).body(Map.of("error", "Administrator access required"));
        Object enabledValue = body.get("enabled"); if (!(enabledValue instanceof Boolean enabled)) return ResponseEntity.badRequest().body(Map.of("error", "enabled must be a boolean"));
        try { social.setAdminUserEnabled(admin.getId(), id, enabled, String.valueOf(body.getOrDefault("reason", ""))); return ResponseEntity.ok(Map.of("message", "Account status updated")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PutMapping("/admin/users/{id}/role") public ResponseEntity<?> updateUserRole(@PathVariable Long id, @RequestBody Map<String, String> body, HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME))) return ResponseEntity.status(403).body(Map.of("error", "Invalid security token"));
        AppUser admin = requireAdmin(session); if (admin == null) return ResponseEntity.status(403).body(Map.of("error", "Administrator access required"));
        try { social.changeAdminUserRole(admin.getId(), id, body.get("role")); return ResponseEntity.ok(Map.of("message", "User role updated")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @GetMapping("/admin/reports") public ResponseEntity<?> reports(HttpSession session) {
        AppUser user = requireAdmin(session); return user == null ? ResponseEntity.status(403).body(Map.of("error", "Administrator access required")) : ResponseEntity.ok(social.openReports());
    }
    @PostMapping("/admin/reports/{id}/{decision}") public ResponseEntity<?> resolveReport(@PathVariable Long id, @PathVariable String decision, HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME))) return ResponseEntity.status(403).body(Map.of("error", "Invalid security token"));
        AppUser admin = requireAdmin(session); if (admin == null) return ResponseEntity.status(403).body(Map.of("error", "Administrator access required"));
        try { social.resolveReport(admin.getId(), id, decision.toUpperCase()); return ResponseEntity.ok(Map.of("message", "Report updated")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    private AppUser requireAdmin(HttpSession session) {
        Object id = session.getAttribute("userId");
        if (id == null) return null;
        AppUser user = social.user((Long) id);
        return "ADMIN".equals(user.getRole()) ? user : null;
    }
}
