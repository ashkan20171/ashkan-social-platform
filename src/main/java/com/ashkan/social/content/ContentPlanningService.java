package com.ashkan.social.content;

import com.ashkan.social.model.ContentPlan;
import com.ashkan.social.model.Post;
import com.ashkan.social.repository.ContentPlanRepository;
import com.ashkan.social.repository.PostRepository;
import com.ashkan.social.service.SocialService;
import com.ashkan.social.model.AppUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ContentPlanningService {
    private final ContentPlanRepository plans;
    private final PostRepository posts;
    private final SocialService social;
    public ContentPlanningService(ContentPlanRepository plans, PostRepository posts, SocialService social) {
        this.plans = plans; this.posts = posts; this.social = social;
    }

    @Transactional(readOnly = true)
    public List<Map<String,Object>> list(Long ownerId) {
        return plans.findByOwnerIdOrderByUpdatedAtDesc(ownerId).stream().map(this::view).toList();
    }
    @Transactional
    public Map<String,Object> create(Long ownerId, String content, String imageUrl, LocalDateTime scheduledAt) {
        validate(content, imageUrl, scheduledAt);
        ContentPlan plan = plans.save(new ContentPlan(social.user(ownerId), content.trim(), cleanImage(imageUrl)));
        if (scheduledAt != null) plan.schedule(scheduledAt);
        return view(plan);
    }
    @Transactional
    public Map<String,Object> update(Long ownerId, Long id, String content, String imageUrl, LocalDateTime scheduledAt) {
        validate(content, imageUrl, scheduledAt);
        ContentPlan plan = owned(ownerId, id);
        plan.edit(content.trim(), cleanImage(imageUrl));
        if (scheduledAt == null) plan.saveDraft(); else plan.schedule(scheduledAt);
        return view(plan);
    }
    @Transactional
    public Map<String,Object> publishNow(Long ownerId, Long id) {
        ContentPlan plan = owned(ownerId, id);
        return view(publish(plan));
    }
    @Transactional
    public void delete(Long ownerId, Long id) { plans.delete(owned(ownerId, id)); }

    @Transactional
    public int publishDue() {
        List<ContentPlan> due = plans.findTop100ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(
                ContentPlan.Status.SCHEDULED, LocalDateTime.now());
        due.forEach(this::publish);
        return due.size();
    }
    private ContentPlan publish(ContentPlan plan) {
        if (plan.getStatus() == ContentPlan.Status.PUBLISHED) return plan;
        AppUser author = plan.getOwner();
        Post post = posts.save(new Post(author, plan.getContent(), plan.getImageUrl()));
        plan.markPublished(post.getId());
        return plan;
    }
    private ContentPlan owned(Long ownerId, Long id) {
        ContentPlan plan = plans.findById(id).orElseThrow(() -> new IllegalArgumentException("Content item not found"));
        if (!plan.getOwner().getId().equals(ownerId)) throw new IllegalArgumentException("You cannot manage this content item");
        if (plan.getStatus() == ContentPlan.Status.PUBLISHED) throw new IllegalArgumentException("This content has already been published");
        return plan;
    }
    private void validate(String content, String imageUrl, LocalDateTime scheduledAt) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Post cannot be empty");
        if (content.length() > 2000) throw new IllegalArgumentException("Post is too long");
        if (imageUrl != null && imageUrl.length() > 700) throw new IllegalArgumentException("Image URL is too long");
        if (scheduledAt != null && (!scheduledAt.isAfter(LocalDateTime.now()) || scheduledAt.isAfter(LocalDateTime.now().plusDays(365))))
            throw new IllegalArgumentException("Schedule time must be in the future and within 365 days");
    }
    private String cleanImage(String imageUrl) { return imageUrl == null || imageUrl.isBlank() ? null : imageUrl.trim(); }
    private Map<String,Object> view(ContentPlan p) {
        return Map.of("id", p.getId(), "content", p.getContent(), "imageUrl", p.getImageUrl() == null ? "" : p.getImageUrl(),
                "status", p.getStatus().name(), "scheduledAt", p.getScheduledAt() == null ? "" : p.getScheduledAt().toString(),
                "createdAt", p.getCreatedAt().toString(), "updatedAt", p.getUpdatedAt().toString(),
                "publishedPostId", p.getPublishedPostId() == null ? 0L : p.getPublishedPostId());
    }
}
