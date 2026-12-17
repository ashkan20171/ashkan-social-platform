package com.ashkan.social.controller;

import com.ashkan.social.model.*;
import com.ashkan.social.repository.*;
import com.ashkan.social.security.SessionGuard;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/groups/{groupId}/events")
public class CommunityEventsController {
    private final ChatGroupRepository groups;
    private final ChatGroupMemberRepository members;
    private final CommunityEventRepository events;
    private final UserRepository users;
    private final CommunityEventRsvpRepository rsvps;
    public CommunityEventsController(ChatGroupRepository groups, ChatGroupMemberRepository members, CommunityEventRepository events, UserRepository users, CommunityEventRsvpRepository rsvps) {
        this.groups = groups; this.members = members; this.events = events; this.users = users; this.rsvps = rsvps;
    }
    private Long current(HttpSession session) {
        Object value = session.getAttribute("userId");
        if (!(value instanceof Long id)) throw new IllegalArgumentException("Please sign in first");
        return id;
    }
    private Long mutate(HttpSession session, HttpServletRequest request) {
        if (!SessionGuard.valid(session, request.getHeader(SessionGuard.HEADER_NAME))) throw new IllegalArgumentException("Invalid security token. Refresh the page and try again.");
        return current(session);
    }
    private ChatGroup requireMember(Long groupId, Long userId) {
        ChatGroup group = groups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Community not found"));
        if (!members.existsByGroupIdAndUserId(groupId, userId)) throw new IllegalArgumentException("Join this community first");
        return group;
    }
    private void requireAdmin(Long groupId, Long userId) {
        ChatGroupMember member = members.findByGroupIdAndUserId(groupId, userId).orElseThrow(() -> new IllegalArgumentException("Join this community first"));
        if (!List.of("OWNER", "ADMIN", "MODERATOR").contains(member.getRole())) throw new IllegalArgumentException("Moderator permission required");
    }
    private Map<String,Object> view(CommunityEvent event) {
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("id", event.getId()); result.put("groupId", event.getGroup().getId()); result.put("title", event.getTitle());
        result.put("description", event.getDescription()); result.put("startsAt", event.getStartsAt()); result.put("endsAt", event.getEndsAt());
        result.put("creatorUsername", event.getCreator().getUsername()); result.put("cancelled", event.isCancelled());
        result.put("goingCount", rsvps.countByEventIdAndStatus(event.getId(), "GOING"));
        result.put("interestedCount", rsvps.countByEventIdAndStatus(event.getId(), "INTERESTED"));
        return result;
    }
    @GetMapping @Transactional(readOnly = true)
    public ResponseEntity<?> list(@PathVariable Long groupId, HttpSession session) {
        try { Long uid = current(session); requireMember(groupId, uid); return ResponseEntity.ok(events.findTop100ByGroupIdOrderByStartsAtAsc(groupId).stream().map(e -> { Map<String,Object> v=view(e); v.put("myRsvp",rsvps.findByEventIdAndUserId(e.getId(),uid).map(CommunityEventRsvp::getStatus).orElse("NONE")); return v; }).toList()); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
    @PostMapping @Transactional
    public ResponseEntity<?> create(@PathVariable Long groupId, @RequestBody Map<String,String> body, HttpSession session, HttpServletRequest request) {
        try {
            Long uid = mutate(session, request); requireAdmin(groupId, uid);
            String title = Objects.toString(body.get("title"), "").trim();
            if (title.isBlank() || title.length() > 120) throw new IllegalArgumentException("Event title must contain 1–120 characters");
            String description = Objects.toString(body.get("description"), "").trim();
            if (description.length() > 1000) throw new IllegalArgumentException("Description must be 1000 characters or fewer");
            LocalDateTime start;
            try { start = LocalDateTime.parse(Objects.toString(body.get("startsAt"), "")); }
            catch (Exception e) { throw new IllegalArgumentException("A valid start date is required"); }
            LocalDateTime end = null;
            if (body.get("endsAt") != null && !body.get("endsAt").isBlank()) {
                try { end = LocalDateTime.parse(body.get("endsAt")); }
                catch (Exception e) { throw new IllegalArgumentException("Invalid event end date"); }
                if (!end.isAfter(start)) throw new IllegalArgumentException("Event end must be after its start");
            }
            if (start.isBefore(LocalDateTime.now().minusMinutes(1)) || start.isAfter(LocalDateTime.now().plusYears(1))) throw new IllegalArgumentException("Event must be scheduled within the next year");
            ChatGroup group = groups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Community not found"));
            CommunityEvent saved = events.save(new CommunityEvent(group, users.findById(uid).orElseThrow(), title, description, start, end));
            return ResponseEntity.ok(view(saved));
        } catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }

    @PostMapping("/{eventId}/rsvp") @Transactional
    public ResponseEntity<?> rsvp(@PathVariable Long groupId, @PathVariable Long eventId, @RequestBody Map<String,String> body, HttpSession session, HttpServletRequest request) {
        try {
            Long uid=mutate(session,request); requireMember(groupId,uid);
            CommunityEvent event=events.findByIdAndGroupId(eventId,groupId).orElseThrow(()->new IllegalArgumentException("Event not found"));
            if(event.isCancelled()) throw new IllegalArgumentException("This event was cancelled");
            String status=Objects.toString(body.get("status"),"").toUpperCase(Locale.ROOT);
            if(!Set.of("GOING","INTERESTED","NOT_GOING").contains(status)) throw new IllegalArgumentException("Choose GOING, INTERESTED, or NOT_GOING");
            CommunityEventRsvp record=rsvps.findByEventIdAndUserId(eventId,uid).orElseGet(()->new CommunityEventRsvp(event,users.findById(uid).orElseThrow(),status));
            record.setStatus(status); rsvps.save(record);
            Map<String,Object> result=view(event); result.put("myRsvp",status); return ResponseEntity.ok(result);
        } catch(IllegalArgumentException e){return ResponseEntity.badRequest().body(Map.of("error",e.getMessage()));}
    }
    @GetMapping(value="/calendar.ics", produces="text/calendar") @Transactional(readOnly=true)
    public ResponseEntity<String> calendar(@PathVariable Long groupId, HttpSession session) {
        try {
            Long uid=current(session); requireMember(groupId,uid);
            StringBuilder ics=new StringBuilder("BEGIN:VCALENDAR\r\nVERSION:2.0\r\nPRODID:-//Ashkan Social//Community Calendar//EN\r\nCALSCALE:GREGORIAN\r\n");
            for(CommunityEvent e:events.findTop100ByGroupIdOrderByStartsAtAsc(groupId)) if(!e.isCancelled()) {
                ics.append("BEGIN:VEVENT\r\nUID:").append(e.getId()).append("-ashkan-social\r\nDTSTAMP:").append(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'").withZone(java.time.ZoneOffset.UTC).format(java.time.Instant.now())).append("\r\nDTSTART:").append(e.getStartsAt().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss"))).append("\r\nSUMMARY:").append(icsEscape(e.getTitle())).append("\r\nDESCRIPTION:").append(icsEscape(Objects.toString(e.getDescription(),""))).append("\r\nEND:VEVENT\r\n");
            }
            ics.append("END:VCALENDAR\r\n");
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=community-"+groupId+".ics").contentType(MediaType.parseMediaType("text/calendar; charset=UTF-8")).body(ics.toString());
        } catch(IllegalArgumentException e){return ResponseEntity.badRequest().body("");}
    }
    private String icsEscape(String value){return value.replace("\\","\\\\").replace(";","\\;").replace(",","\\,").replace("\r"," ").replace("\n","\\n");}

    @PostMapping("/{eventId}/cancel") @Transactional
    public ResponseEntity<?> cancel(@PathVariable Long groupId, @PathVariable Long eventId, HttpSession session, HttpServletRequest request) {
        try { Long uid = mutate(session, request); requireAdmin(groupId, uid); CommunityEvent event = events.findByIdAndGroupId(eventId, groupId).orElseThrow(() -> new IllegalArgumentException("Event not found")); event.cancel(); return ResponseEntity.ok(view(event)); }
        catch (IllegalArgumentException e) { return ResponseEntity.badRequest().body(Map.of("error", e.getMessage())); }
    }
}
