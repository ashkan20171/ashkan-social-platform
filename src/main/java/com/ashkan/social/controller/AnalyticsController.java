package com.ashkan.social.controller;

import com.ashkan.social.model.Post;
import com.ashkan.social.repository.CommentRepository;
import com.ashkan.social.repository.FollowRepository;
import com.ashkan.social.repository.LikeRepository;
import com.ashkan.social.repository.PostRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Creator metrics derived only from persisted social activity. */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    private final PostRepository posts;
    private final LikeRepository likes;
    private final CommentRepository comments;
    private final FollowRepository follows;

    public AnalyticsController(PostRepository posts, LikeRepository likes, CommentRepository comments, FollowRepository follows) {
        this.posts = posts; this.likes = likes; this.comments = comments; this.follows = follows;
    }

    @GetMapping("/overview")
    public ResponseEntity<?> overview(HttpSession session) {
        Object value = session.getAttribute("userId");
        if (!(value instanceof Long userId)) return ResponseEntity.status(401).body(Map.of("error", "Please sign in first"));
        List<Post> authored = posts.findByAuthorIdOrderByCreatedAtDesc(userId);
        long totalLikes = 0, totalComments = 0, bestScore = -1;
        Post best = null;
        LocalDate today = LocalDate.now();
        Map<LocalDate, long[]> daily = new LinkedHashMap<>();
        for (int i=6; i>=0; i--) daily.put(today.minusDays(i), new long[3]);
        for (Post post : authored) {
            long postLikes = likes.countByPostId(post.getId());
            long postComments = comments.countByPostId(post.getId());
            totalLikes += postLikes; totalComments += postComments;
            long score = postLikes + postComments;
            if (score > bestScore) { bestScore = score; best = post; }
            long[] day = daily.get(post.getCreatedAt().toLocalDate());
            if (day != null) { day[0]++; day[1] += postLikes; day[2] += postComments; }
        }
        List<Map<String,Object>> activity = new ArrayList<>();
        daily.forEach((date, counts) -> activity.add(Map.of("date", date.toString(), "posts", counts[0], "likes", counts[1], "comments", counts[2])));
        Map<String,Object> topPost = best == null ? Map.of() : Map.of("id", best.getId(), "content", best.getContent(), "createdAt", best.getCreatedAt().toString(), "likes", likes.countByPostId(best.getId()), "comments", comments.countByPostId(best.getId()), "engagement", Math.max(0,bestScore));
        double average = authored.isEmpty() ? 0.0 : Math.round(((double)(totalLikes+totalComments)/authored.size())*100.0)/100.0;
        Map<String,Object> result = new LinkedHashMap<>();
        result.put("posts", authored.size()); result.put("likes", totalLikes); result.put("comments", totalComments);
        result.put("followers", follows.countByFollowingId(userId)); result.put("averageInteractionsPerPost", average);
        result.put("activity", activity); result.put("topPost", topPost);
        result.put("period", Map.of("from",today.minusDays(6).toString(),"to",today.toString()));
        result.put("metricsNote", "Views, reach and historical follower growth are not tracked in this release.");
        return ResponseEntity.ok(result);
    }
}
