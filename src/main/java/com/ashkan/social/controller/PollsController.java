package com.ashkan.social.controller;

import com.ashkan.social.model.AppUser;
import com.ashkan.social.model.Poll;
import com.ashkan.social.model.PollVote;
import com.ashkan.social.repository.PollRepository;
import com.ashkan.social.repository.PollVoteRepository;
import com.ashkan.social.repository.UserRepository;
import com.ashkan.social.security.SessionGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/polls")
public class PollsController {
    private final PollRepository polls;
    private final PollVoteRepository votes;
    private final UserRepository users;
    public PollsController(PollRepository polls, PollVoteRepository votes, UserRepository users) {
        this.polls = polls; this.votes = votes; this.users = users;
    }
    private Long current(HttpSession session) {
        Object id = session.getAttribute("userId");
        if (!(id instanceof Long value)) throw new IllegalArgumentException("Please sign in first");
        return value;
    }
    private Long mutationUser(HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME))) throw new IllegalArgumentException("Invalid security token. Refresh the page and try again.");
        return current(session);
    }
    private Map<String,Object> view(Poll poll, Long userId) {
        List<PollVote> allVotes = votes.findByPollId(poll.getId());
        long total = allVotes.size();
        List<Map<String,Object>> options = new ArrayList<>();
        for (int i = 0; i < poll.getOptions().size(); i++) {
            int optionIndex = i;
            long count = allVotes.stream().filter(v -> v.getOptionIndex() == optionIndex).count();
            Map<String,Object> option = new LinkedHashMap<>();
            option.put("index", i); option.put("text", poll.getOptions().get(i)); option.put("votes", count);
            option.put("percent", total == 0 ? 0 : Math.round(count * 100.0 / total));
            options.add(option);
        }
        Optional<PollVote> mine = userId == null ? Optional.empty() : votes.findByPollIdAndUserId(poll.getId(), userId);
        Map<String,Object> creator = new LinkedHashMap<>();
        creator.put("id", poll.getCreator().getId()); creator.put("username", poll.getCreator().getUsername());
        creator.put("displayName", poll.getCreator().getDisplayName()); creator.put("avatarUrl", poll.getCreator().getAvatarUrl());
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id", poll.getId()); result.put("question", poll.getQuestion()); result.put("options", options);
        result.put("visibility", poll.getVisibility()); result.put("createdAt", poll.getCreatedAt()); result.put("expiresAt", poll.getExpiresAt());
        result.put("creator", creator); result.put("totalVotes", total); result.put("myVote", mine.map(PollVote::getOptionIndex).orElse(null));
        result.put("expired", poll.isExpired()); result.put("canVote", userId != null && mine.isEmpty() && !poll.isExpired());
        result.put("canManage", userId != null && Objects.equals(userId, poll.getCreator().getId()));
        return result;
    }
    @GetMapping @Transactional(readOnly = true)
    public ResponseEntity<?> list(HttpSession session) {
        Object raw = session.getAttribute("userId"); Long uid = raw instanceof Long id ? id : null;
        List<Poll> result = uid == null ? polls.findTop100ByVisibilityOrderByCreatedAtDesc("PUBLIC") : polls.findTop100ByVisibilityOrCreatorIdOrderByCreatedAtDesc("PUBLIC", uid);
        return ResponseEntity.ok(result.stream().filter(p -> p.getGroup() == null && ("PUBLIC".equals(p.getVisibility()) || Objects.equals(uid, p.getCreator().getId()))).map(p -> view(p, uid)).toList());
    }
    @PostMapping @Transactional
    public ResponseEntity<?> create(@RequestBody Map<String,Object> body, HttpSession session, HttpServletRequest request) {
        try {
            Long uid = mutationUser(session, request);
            String question = Objects.toString(body.get("question"), "").trim();
            if (question.isBlank() || question.length() > 240) throw new IllegalArgumentException("Question must contain 1 to 240 characters");
            Object rawOptions = body.get("options");
            if (!(rawOptions instanceof List<?> values) || values.size() < 2 || values.size() > 8) throw new IllegalArgumentException("A poll must have between 2 and 8 options");
            List<String> options = values.stream().map(v -> Objects.toString(v, "").trim()).toList();
            if (options.stream().anyMatch(s -> s.isBlank() || s.length() > 100)) throw new IllegalArgumentException("Each option must contain 1 to 100 characters");
            if (options.stream().map(s -> s.toLowerCase(Locale.ROOT)).distinct().count() != options.size()) throw new IllegalArgumentException("Poll options must be unique");
            String visibility = Objects.toString(body.getOrDefault("visibility", "PUBLIC"), "PUBLIC").toUpperCase(Locale.ROOT);
            if (!Set.of("PUBLIC", "PRIVATE").contains(visibility)) throw new IllegalArgumentException("Invalid poll visibility");
            LocalDateTime expiresAt = null;
            String expiry = Objects.toString(body.get("expiresAt"), "").trim();
            if (!expiry.isEmpty()) {
                try { expiresAt = LocalDateTime.parse(expiry); }
                catch (Exception e) { throw new IllegalArgumentException("Invalid poll end date"); }
                if (!expiresAt.isAfter(LocalDateTime.now().plusMinutes(1)) || expiresAt.isAfter(LocalDateTime.now().plusDays(30))) throw new IllegalArgumentException("Poll duration must be between 1 minute and 30 days");
            }
            AppUser creator = users.findById(uid).orElseThrow(() -> new IllegalArgumentException("User not found"));
            Poll poll = polls.save(new Poll(creator, question, options, visibility, expiresAt));
            return ResponseEntity.ok(view(poll, uid));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping("/{id}/vote") @Transactional
    public ResponseEntity<?> vote(@PathVariable Long id, @RequestBody Map<String,Object> body, HttpSession session, HttpServletRequest request) {
        try {
            Long uid = mutationUser(session, request);
            Poll poll = polls.findById(id).orElseThrow(() -> new IllegalArgumentException("Poll not found"));
            if (poll.getGroup() != null) throw new IllegalArgumentException("Vote through the community poll endpoint");
            if ("PRIVATE".equals(poll.getVisibility()) && !Objects.equals(uid, poll.getCreator().getId())) throw new IllegalArgumentException("This poll is private");
            if (poll.isExpired()) throw new IllegalArgumentException("This poll has ended");
            if (votes.existsByPollIdAndUserId(id, uid)) throw new IllegalArgumentException("You have already voted in this poll");
            Object raw = body.get("optionIndex");
            if (!(raw instanceof Number number)) throw new IllegalArgumentException("Choose an option");
            int index = number.intValue();
            if (index < 0 || index >= poll.getOptions().size()) throw new IllegalArgumentException("Invalid poll option");
            AppUser user = users.findById(uid).orElseThrow(() -> new IllegalArgumentException("User not found"));
            votes.saveAndFlush(new PollVote(poll, user, index));
            return ResponseEntity.ok(view(poll, uid));
        } catch (DataIntegrityViolationException e) { return ResponseEntity.badRequest().body(Map.of("error", "You have already voted in this poll")); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @DeleteMapping("/{id}") @Transactional
    public ResponseEntity<?> delete(@PathVariable Long id, HttpSession session, HttpServletRequest request) {
        try {
            Long uid = mutationUser(session, request);
            Poll poll = polls.findById(id).orElseThrow(() -> new IllegalArgumentException("Poll not found"));
            if (poll.getGroup() != null) throw new IllegalArgumentException("Manage this poll from its community");
            if (!Objects.equals(uid, poll.getCreator().getId())) throw new IllegalArgumentException("You cannot delete this poll");
            votes.deleteAll(votes.findByPollId(id)); polls.delete(poll);
            return ResponseEntity.ok(Map.of("deleted", true));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
}
