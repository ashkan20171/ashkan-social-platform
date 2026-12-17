package com.ashkan.social.controller;

import com.ashkan.social.model.Post;
import com.ashkan.social.reports.ReportCsv;
import com.ashkan.social.repository.CommentRepository;
import com.ashkan.social.repository.FollowRepository;
import com.ashkan.social.repository.LikeRepository;
import com.ashkan.social.repository.PostRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsExportController {
    private final PostRepository posts;
    private final LikeRepository likes;
    private final CommentRepository comments;
    private final FollowRepository follows;

    public AnalyticsExportController(PostRepository posts, LikeRepository likes,
                                     CommentRepository comments, FollowRepository follows) {
        this.posts = posts;
        this.likes = likes;
        this.comments = comments;
        this.follows = follows;
    }

    @GetMapping(value = "/export.csv", produces = "text/csv")
    public ResponseEntity<?> exportCsv(
            HttpSession session,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        Object value = session.getAttribute("userId");
        if (!(value instanceof Long userId)) {
            return ResponseEntity.status(401).body("Please sign in first");
        }
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(29) : from;
        if (start.isAfter(end) || start.plusYears(2).isBefore(end)) {
            return ResponseEntity.badRequest().body("Invalid date range. Select a period of up to two years.");
        }

        List<Post> authored = posts.findByAuthorIdOrderByCreatedAtDesc(userId).stream()
                .filter(post -> {
                    LocalDate date = post.getCreatedAt().toLocalDate();
                    return !date.isBefore(start) && !date.isAfter(end);
                }).toList();

        StringBuilder csv = new StringBuilder("\uFEFF");
        csv.append(ReportCsv.row("Ashkan Social Analytics Report"));
        csv.append(ReportCsv.row("From", start, "To", end));
        csv.append(ReportCsv.row("Current followers", follows.countByFollowingId(userId)));
        csv.append(ReportCsv.row("Post ID", "Created at", "Content", "Likes", "Comments", "Interactions"));
        long totalLikes = 0;
        long totalComments = 0;
        for (Post post : authored) {
            long postLikes = likes.countByPostId(post.getId());
            long postComments = comments.countByPostId(post.getId());
            totalLikes += postLikes;
            totalComments += postComments;
            csv.append(ReportCsv.row(post.getId(), post.getCreatedAt(), post.getContent(),
                    postLikes, postComments, postLikes + postComments));
        }
        csv.append(ReportCsv.row("TOTAL", "", "", totalLikes, totalComments, totalLikes + totalComments));
        byte[] body = csv.toString().getBytes(StandardCharsets.UTF_8);
        String filename = "ashkan-social-report-" + start + "-to-" + end + ".csv";
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(body);
    }
}
