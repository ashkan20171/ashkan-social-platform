package com.ashkan.social.analytics;

import com.ashkan.social.controller.AnalyticsController;
import com.ashkan.social.model.Post;
import com.ashkan.social.repository.CommentRepository;
import com.ashkan.social.repository.FollowRepository;
import com.ashkan.social.repository.LikeRepository;
import com.ashkan.social.repository.PostRepository;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AnalyticsControllerTest {
    private PostRepository posts;
    private LikeRepository likes;
    private CommentRepository comments;
    private FollowRepository follows;
    private AnalyticsController controller;

    @BeforeEach void setUp() {
        posts = mock(PostRepository.class);
        likes = mock(LikeRepository.class);
        comments = mock(CommentRepository.class);
        follows = mock(FollowRepository.class);
        controller = new AnalyticsController(posts, likes, comments, follows);
    }

    @Test void rejectsAnonymousSession() {
        HttpSession session = mock(HttpSession.class);
        ResponseEntity<?> response = controller.overview(session);
        assertEquals(401, response.getStatusCode().value());
        verifyNoInteractions(posts, likes, comments, follows);
    }

    @Test void returnsZeroMetricsForAccountWithoutPosts() {
        HttpSession session = mock(HttpSession.class);
        when(session.getAttribute("userId")).thenReturn(42L);
        when(posts.findByAuthorIdOrderByCreatedAtDesc(42L)).thenReturn(List.of());
        when(follows.countByFollowingId(42L)).thenReturn(3L);

        ResponseEntity<?> response = controller.overview(session);
        assertEquals(200, response.getStatusCode().value());
        Map<?, ?> body = (Map<?, ?>) response.getBody();
        assertEquals(0, body.get("posts"));
        assertEquals(0L, body.get("likes"));
        assertEquals(0L, body.get("comments"));
        assertEquals(3L, body.get("followers"));
        assertEquals(7, ((List<?>) body.get("activity")).size());
        assertTrue(((Map<?, ?>) body.get("topPost")).isEmpty());
    }
}
