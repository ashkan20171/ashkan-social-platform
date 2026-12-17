package com.ashkan.social.service;

import com.ashkan.social.dto.ApiDtos.*;
import com.ashkan.social.model.*;
import com.ashkan.social.dto.StoryView;
import com.ashkan.social.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class SocialService {
    private final UserRepository users;
    private final UserRewardEventRepository rewardEvents;
    private final PostRepository posts;
    private final CommentRepository comments;
    private final CommentReactionRepository commentReactions;
    private final LikeRepository likes;
    private final FollowRepository follows;
    private final FollowRequestRepository followRequests;
    private final UserRelationshipRepository relationships;
    private final DirectMessageRepository messages;
    private final NotificationRepository notifications;
    private final NotificationPreferenceRepository notificationPreferences;
    private final ContentReportRepository reports;
    private final AdminAuditLogRepository auditLogs;
    private final UserSessionService userSessions;
    private final StoryRepository stories;
    private final ChatGroupRepository chatGroups;
    private final ChatGroupMemberRepository groupMembers;
    private final GroupMessageRepository groupMessages;
    private final CommunityJoinRequestRepository joinRequests;
    private final PasswordEncoder encoder;
    private final org.springframework.context.ApplicationEventPublisher eventPublisher;

    public SocialService(UserRepository users, UserRewardEventRepository rewardEvents, PostRepository posts, CommentRepository comments, CommentReactionRepository commentReactions,
                         LikeRepository likes, FollowRepository follows, FollowRequestRepository followRequests, UserRelationshipRepository relationships, DirectMessageRepository messages,
                         NotificationRepository notifications, NotificationPreferenceRepository notificationPreferences, ContentReportRepository reports, AdminAuditLogRepository auditLogs, StoryRepository stories,
                         ChatGroupRepository chatGroups, ChatGroupMemberRepository groupMembers,
                         GroupMessageRepository groupMessages, CommunityJoinRequestRepository joinRequests, PasswordEncoder encoder, UserSessionService userSessions,
                         org.springframework.context.ApplicationEventPublisher eventPublisher) {
        this.users = users; this.rewardEvents = rewardEvents; this.posts = posts; this.comments = comments; this.commentReactions = commentReactions; this.likes = likes;
        this.follows = follows; this.followRequests = followRequests; this.relationships = relationships; this.messages = messages; this.notifications = notifications; this.notificationPreferences = notificationPreferences;
        this.reports = reports; this.auditLogs = auditLogs; this.userSessions = userSessions; this.stories = stories; this.chatGroups = chatGroups;
        this.groupMembers = groupMembers; this.groupMessages = groupMessages; this.joinRequests = joinRequests; this.encoder = encoder; this.eventPublisher = eventPublisher;
    }

    @Transactional
    public AppUser register(String username, String email, String password, String displayName) {
        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim().toLowerCase();
        if (users.existsByUsername(normalizedUsername)) throw new IllegalArgumentException("Username is already taken");
        if (users.existsByEmail(normalizedEmail)) throw new IllegalArgumentException("Email is already registered");
        String name = displayName == null ? normalizedUsername : displayName.trim();
        if (name.isBlank() || name.length() > 80) throw new IllegalArgumentException("Display name must contain 1–80 characters");
        return users.save(new AppUser(normalizedUsername, normalizedEmail, encoder.encode(password), name));
    }

    public AppUser authenticate(String username, String password) {
        AppUser user = users.findByUsername(username == null ? "" : username.trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));
        if (!user.isEnabled() || password == null || !encoder.matches(password, user.getPassword()))
            throw new IllegalArgumentException("Invalid username or password");
        return user;
    }

    public AppUser user(Long id) { return users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found")); }

    private boolean isBlockedEitherWay(Long firstId, Long secondId) {
        return relationships.existsByOwnerIdAndTargetIdAndType(firstId, secondId, "BLOCK")
                || relationships.existsByOwnerIdAndTargetIdAndType(secondId, firstId, "BLOCK");
    }

    private void ensureNotBlocked(Long actorId, Long targetId) {
        if (actorId.equals(targetId)) return;
        if (isBlockedEitherWay(actorId, targetId))
            throw new IllegalArgumentException("This interaction is unavailable");
    }

    private void ensureNotRestricted(Long actorId, Long targetId) {
        ensureNotBlocked(actorId, targetId);
        if (!actorId.equals(targetId)
                && relationships.existsByOwnerIdAndTargetIdAndType(targetId, actorId, "RESTRICT"))
            throw new IllegalArgumentException("This user has limited interactions with you");
    }

    @Transactional
    public void blockUser(Long ownerId, Long targetId) {
        if (ownerId.equals(targetId)) throw new IllegalArgumentException("You cannot block yourself");
        AppUser owner = user(ownerId), target = user(targetId);
        if (!relationships.existsByOwnerIdAndTargetIdAndType(ownerId, targetId, "BLOCK"))
            relationships.save(new UserRelationship(owner, target, "BLOCK"));
        follows.deleteByFollowerIdAndFollowingId(ownerId, targetId);
        follows.deleteByFollowerIdAndFollowingId(targetId, ownerId);
        followRequests.findByRequesterIdAndTargetId(ownerId, targetId).ifPresent(r -> r.setStatus("CANCELED"));
        followRequests.findByRequesterIdAndTargetId(targetId, ownerId).ifPresent(r -> r.setStatus("CANCELED"));
        relationships.deleteByOwnerIdAndTargetIdAndType(ownerId, targetId, "RESTRICT");
        relationships.deleteByOwnerIdAndTargetIdAndType(targetId, ownerId, "RESTRICT");
    }

    @Transactional
    public void unblockUser(Long ownerId, Long targetId) {
        relationships.deleteByOwnerIdAndTargetIdAndType(ownerId, targetId, "BLOCK");
    }

    @Transactional
    public void restrictUser(Long ownerId, Long targetId) {
        if (ownerId.equals(targetId)) throw new IllegalArgumentException("You cannot restrict yourself");
        AppUser owner = user(ownerId), target = user(targetId);
        ensureNotBlocked(ownerId, targetId);
        if (!relationships.existsByOwnerIdAndTargetIdAndType(ownerId, targetId, "RESTRICT"))
            relationships.save(new UserRelationship(owner, target, "RESTRICT"));
    }

    @Transactional
    public void unrestrictUser(Long ownerId, Long targetId) {
        relationships.deleteByOwnerIdAndTargetIdAndType(ownerId, targetId, "RESTRICT");
    }

    @Transactional(readOnly = true)
    public List<RelationshipUserView> relationshipUsers(Long ownerId, String type) {
        if (!List.of("BLOCK", "RESTRICT").contains(type)) throw new IllegalArgumentException("Invalid relationship type");
        return relationships.findByOwnerIdAndTypeOrderByCreatedAtDesc(ownerId, type).stream()
                .map(r -> new RelationshipUserView(r.getTarget().getId(), r.getTarget().getUsername(),
                        r.getTarget().getDisplayName(), r.getTarget().getAvatarUrl(), r.getCreatedAt())).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Boolean> relationshipStatus(Long ownerId, Long targetId) {
        return Map.of("blocked", isBlockedEitherWay(ownerId, targetId),
                "blockedByMe", relationships.existsByOwnerIdAndTargetIdAndType(ownerId, targetId, "BLOCK"),
                "restricted", relationships.existsByOwnerIdAndTargetIdAndType(ownerId, targetId, "RESTRICT"));
    }

    private boolean canViewProfile(Long viewerId, AppUser author) {
        if (viewerId != null && isBlockedEitherWay(viewerId, author.getId())) return false;
        if (!"PRIVATE".equalsIgnoreCase(author.getProfileVisibility())) return true;
        return viewerId != null && (viewerId.equals(author.getId())
                || follows.existsByFollowerIdAndFollowingId(viewerId, author.getId()));
    }

    public UserView view(AppUser user) {
        return new UserView(user.getId(), user.getUsername(), user.getDisplayName(), user.getBio(), user.getAvatarUrl(),
                user.getCoverUrl(), user.getWebsite(), user.getLocation(), follows.countByFollowingId(user.getId()), follows.countByFollowerId(user.getId()), user.getRole());
    }

    private PostView postView(Post post, Long viewerId) {
        SharedPostView shared = null;
        if (post.getRepostOf() != null) {
            Post original = post.getRepostOf();
            shared = new SharedPostView(original.getId(), original.getContent(), original.getImageUrl(),
                    original.getCreatedAt(), view(original.getAuthor()));
        }
        return new PostView(post.getId(), post.getContent(), post.getImageUrl(), post.getCreatedAt(),
                view(post.getAuthor()), likes.countByPostId(post.getId()),
                viewerId != null && likes.existsByUserIdAndPostId(viewerId, post.getId()),
                comments.findByPostIdOrderByCreatedAtAsc(post.getId()).size(),
                post.isRepost(), post.isRepost() ? posts.countByRepostOfId(post.getRepostOf().getId()) : posts.countByRepostOfId(post.getId()),
                shared, post.isDraft(), post.isPinned(), post.getEditedAt());
    }

    @Transactional(readOnly = true)
    public FeedPage feedPage(Long viewerId, String requestedMode, Long beforeId, int requestedSize) {
        String mode = requestedMode == null ? "FOR_YOU" : requestedMode.trim().toUpperCase(java.util.Locale.ROOT);
        if (!java.util.Set.of("FOR_YOU", "FOLLOWING", "SMART", "TRENDING", "MEDIA", "TEXT").contains(mode))
            throw new IllegalArgumentException("Unsupported feed mode");
        int size = Math.max(1, Math.min(requestedSize, 30));

        if (mode.equals("SMART") || mode.equals("TRENDING") || mode.equals("MEDIA") || mode.equals("TEXT")) {
            List<Post> candidates = posts.findTop500ByDeletedAtIsNullAndDraftFalseOrderByCreatedAtDesc().stream()
                    .filter(post -> canViewProfile(viewerId, post.getAuthor())).toList();
            if (mode.equals("MEDIA")) candidates = candidates.stream()
                    .filter(post -> post.getImageUrl() != null && !post.getImageUrl().isBlank()).toList();
            if (mode.equals("TEXT")) candidates = candidates.stream()
                    .filter(post -> post.getImageUrl() == null || post.getImageUrl().isBlank()).toList();

            final Long viewer = viewerId;
            final java.util.Set<Long> followed = viewer == null ? java.util.Set.of()
                    : new java.util.HashSet<>(follows.findFollowingIds(viewer));
            final java.util.Set<String> interests = viewer == null ? java.util.Set.of() : likedHashtags(viewer);
            List<Long> candidateIds = candidates.stream().map(Post::getId).toList();
            if (candidateIds.isEmpty()) return new FeedPage(List.of(), null, false, mode);
            java.util.Map<Long, Long> likeCounts = aggregateCounts(likes.countForPosts(candidateIds));
            java.util.Map<Long, Long> commentCounts = aggregateCounts(comments.countForPosts(candidateIds));
            java.util.Map<Long, Long> repostCounts = aggregateCounts(posts.countRepostsForPosts(candidateIds));
            java.util.Comparator<Post> ranking;
            if (mode.equals("TRENDING")) {
                ranking = java.util.Comparator.comparingDouble((Post post) -> trendingScore(post, likeCounts, commentCounts, repostCounts)).reversed()
                        .thenComparing(Post::getCreatedAt, java.util.Comparator.reverseOrder());
            } else if (mode.equals("SMART")) {
                ranking = java.util.Comparator.comparingDouble((Post post) -> smartScore(post, followed, interests, likeCounts, commentCounts, repostCounts)).reversed()
                        .thenComparing(Post::getCreatedAt, java.util.Comparator.reverseOrder());
            } else {
                ranking = java.util.Comparator.comparing(Post::getCreatedAt).reversed();
            }
            List<Post> ranked = candidates.stream().sorted(ranking).toList();
            int offset = beforeId == null ? 0 : Math.max(0, beforeId.intValue());
            if (offset >= ranked.size()) return new FeedPage(List.of(), null, false, mode);
            List<Post> selected = ranked.stream().skip(offset).limit(size + 1L).toList();
            boolean hasMore = selected.size() > size;
            List<Post> visible = selected.stream().limit(size).toList();
            List<PostView> items = visible.stream().map(post -> postView(post, viewerId)).toList();
            Long nextCursor = hasMore ? (long) offset + visible.size() : null;
            return new FeedPage(items, nextCursor, hasMore, mode);
        }

        var pageable = PageRequest.of(0, size + 1, Sort.by(Sort.Direction.DESC, "id"));
        Page<Post> page;
        if ("FOLLOWING".equals(mode)) {
            if (viewerId == null) throw new IllegalArgumentException("Sign in to view posts from people you follow");
            List<Long> authorIds = follows.findFollowingIds(viewerId);
            if (authorIds.isEmpty()) return new FeedPage(List.of(), null, false, mode);
            authorIds = new java.util.ArrayList<>(authorIds);
            authorIds.add(viewerId);
            page = beforeId == null ? posts.findByAuthorIdInAndDeletedAtIsNullAndDraftFalseOrderByIdDesc(authorIds, pageable)
                    : posts.findByAuthorIdInAndDeletedAtIsNullAndDraftFalseAndIdLessThanOrderByIdDesc(authorIds, beforeId, pageable);
        } else {
            page = beforeId == null ? posts.findByDeletedAtIsNullAndDraftFalseOrderByIdDesc(pageable)
                    : posts.findByDeletedAtIsNullAndDraftFalseAndIdLessThanOrderByIdDesc(beforeId, pageable);
        }
        List<Post> visibleCandidates = page.getContent().stream()
                .filter(post -> canViewProfile(viewerId, post.getAuthor())).toList();
        boolean hasMore = visibleCandidates.size() > size;
        List<Post> selected = visibleCandidates.stream().limit(size).toList();
        List<PostView> items = selected.stream().map(post -> postView(post, viewerId)).toList();
        Long nextCursor = hasMore && !selected.isEmpty() ? selected.get(selected.size() - 1).getId() : null;
        return new FeedPage(items, nextCursor, hasMore, mode);
    }

    private java.util.Set<String> likedHashtags(Long userId) {
        java.util.Set<String> tags = new java.util.HashSet<>();
        for (PostLike like : likes.findTop100ByUserIdOrderByIdDesc(userId)) {
            tags.addAll(DiscoveryText.hashtags(like.getPost().getContent()));
        }
        return tags;
    }

    private java.util.Map<Long, Long> aggregateCounts(List<Object[]> rows) {
        java.util.Map<Long, Long> counts = new java.util.HashMap<>();
        for (Object[] row : rows) counts.put((Long) row[0], ((Number) row[1]).longValue());
        return counts;
    }

    private double smartScore(Post post, java.util.Set<Long> followed, java.util.Set<String> interests,
                              java.util.Map<Long, Long> likeCounts, java.util.Map<Long, Long> commentCounts,
                              java.util.Map<Long, Long> repostCounts) {
        double score = followed.contains(post.getAuthor().getId()) ? 28.0 : 0.0;
        String content = post.getContent() == null ? "" : post.getContent().toLowerCase(java.util.Locale.ROOT);
        java.util.Set<String> postTags = DiscoveryText.hashtags(content);
        for (String tag : interests) if (postTags.contains(tag)) score += 9.0;
        score += likeCounts.getOrDefault(post.getId(), 0L) * 1.6;
        score += commentCounts.getOrDefault(post.getId(), 0L) * 2.2;
        score += repostCounts.getOrDefault(post.getId(), 0L) * 2.8;
        long ageHours = Math.max(0, java.time.Duration.between(post.getCreatedAt(), java.time.LocalDateTime.now()).toHours());
        score += 22.0 * Math.exp(-ageHours / 36.0);
        return score;
    }

    private double trendingScore(Post post, java.util.Map<Long, Long> likeCounts,
                                 java.util.Map<Long, Long> commentCounts, java.util.Map<Long, Long> repostCounts) {
        long likesCount = likeCounts.getOrDefault(post.getId(), 0L);
        long commentsCount = commentCounts.getOrDefault(post.getId(), 0L);
        long repostCount = repostCounts.getOrDefault(post.getId(), 0L);
        long ageHours = Math.max(0, java.time.Duration.between(post.getCreatedAt(), java.time.LocalDateTime.now()).toHours());
        return (likesCount * 1.5 + commentsCount * 2.5 + repostCount * 3.0 + 1.0) / Math.pow(ageHours + 2.0, 0.72);
    }

    @Transactional(readOnly = true)
    public List<RecommendedUserView> recommendedPeople(Long viewerId) {
        if (viewerId == null) throw new IllegalArgumentException("Sign in to view recommendations");
        user(viewerId);
        java.util.Set<Long> alreadyFollowing = new java.util.HashSet<>(follows.findFollowingIds(viewerId));
        java.util.Map<Long, Integer> mutualCounts = new java.util.HashMap<>();
        for (Long followedId : alreadyFollowing) {
            for (Long candidateId : follows.findFollowerIds(followedId)) {
                if (!candidateId.equals(viewerId) && !alreadyFollowing.contains(candidateId))
                    mutualCounts.merge(candidateId, 1, Integer::sum);
            }
        }
        List<AppUser> candidates = users.findAllByEnabledTrue().stream()
                .filter(candidate -> !candidate.getId().equals(viewerId) && !alreadyFollowing.contains(candidate.getId()))
                .toList();
        java.util.Map<Long, Long> followerCounts = new java.util.HashMap<>();
        candidates.forEach(candidate -> followerCounts.put(candidate.getId(), follows.countByFollowingId(candidate.getId())));
        return candidates.stream().map(candidate -> {
                    int mutual = mutualCounts.getOrDefault(candidate.getId(), 0);
                    String reason = mutual > 0 ? mutual + " mutual connection" + (mutual == 1 ? "" : "s") : "Popular community member";
                    return new RecommendedUserView(view(candidate), mutual, reason);
                })
                .sorted(java.util.Comparator.comparingInt((RecommendedUserView item) -> item.mutualConnections() * 5
                        + (int) Math.min(20, followerCounts.getOrDefault(item.user().id(), 0L))).reversed())
                .limit(20).toList();
    }

    @Transactional(readOnly = true)
    public List<PostView> feed(Long viewerId) {
        return posts.findByDeletedAtIsNullAndDraftFalseOrderByCreatedAtDesc().stream().map(post -> postView(post, viewerId)).toList();
    }

    @Transactional
    public PostView createPost(Long userId, String content, String imageUrl) {
        if (content == null || content.isBlank()) throw new IllegalArgumentException("Post cannot be empty");
        if (content.length() > 2000) throw new IllegalArgumentException("Post is too long");
        if (imageUrl != null && imageUrl.length() > 700) throw new IllegalArgumentException("Image URL is too long");
        String normalizedContent = content.trim();
        if (posts.existsByAuthorIdAndContentIgnoreCaseAndCreatedAtAfterAndDeletedAtIsNull(
                userId, normalizedContent, java.time.LocalDateTime.now().minusMinutes(2)))
            throw new IllegalArgumentException("You have already published this text recently");
        Post post = posts.save(new Post(user(userId), normalizedContent, imageUrl));
        notifyMentions(post.getContent(), userId, java.util.Set.of());
        awardPoints(userId, "post:" + post.getId(), 5);
        return postView(post, userId);
    }

    @Transactional
    public PostView createDraft(Long userId, String content, String imageUrl) {
        String normalized = content == null ? "" : content.trim();
        if (normalized.length() > 2000) throw new IllegalArgumentException("Draft is too long");
        if (imageUrl != null && imageUrl.length() > 700) throw new IllegalArgumentException("Image URL is too long");
        Post draft = new Post(user(userId), normalized, imageUrl);
        draft.saveAsDraft();
        return postView(posts.save(draft), userId);
    }

    @Transactional(readOnly = true)
    public List<PostView> drafts(Long userId) {
        return posts.findByAuthorIdAndDeletedAtIsNullAndDraftTrueOrderByCreatedAtDesc(userId)
                .stream().map(post -> postView(post, userId)).toList();
    }

    @Transactional(readOnly = true)
    public List<PostView> trash(Long userId) {
        return posts.findByAuthorIdAndDeletedAtIsNotNullOrderByDeletedAtDesc(userId)
                .stream().map(post -> postView(post, userId)).toList();
    }

    @Transactional
    public PostView updatePost(Long userId, Long postId, String content, String imageUrl) {
        Post post = ownedPost(userId, postId);
        if (post.getRepostOf() != null) throw new IllegalArgumentException("Reposts cannot be edited as original posts");
        String previousContent = post.getContent();
        String normalized = content == null ? "" : content.trim();
        if (!post.isDraft() && normalized.isBlank()) throw new IllegalArgumentException("Published post cannot be empty");
        if (normalized.length() > 2000) throw new IllegalArgumentException("Post is too long");
        if (imageUrl != null && imageUrl.length() > 700) throw new IllegalArgumentException("Image URL is too long");
        post.edit(normalized, imageUrl);
        notifyMentions(normalized, userId, mentionedUsernames(previousContent));
        return postView(post, userId);
    }

    @Transactional
    public PostView publishDraft(Long userId, Long postId) {
        Post post = ownedPost(userId, postId);
        if (!post.isDraft()) throw new IllegalArgumentException("This post is already published");
        if (post.getContent().isBlank() && (post.getImageUrl() == null || post.getImageUrl().isBlank()))
            throw new IllegalArgumentException("Add text or media before publishing");
        post.publish();
        notifyMentions(post.getContent(), userId, java.util.Set.of());
        return postView(post, userId);
    }

    @Transactional
    public void deletePost(Long userId, Long postId) {
        Post post = ownedPost(userId, postId);
        post.softDelete();
    }

    @Transactional
    public PostView restorePost(Long userId, Long postId) {
        Post post = posts.findById(postId).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        if (!post.getAuthor().getId().equals(userId)) throw new IllegalArgumentException("You can only restore your own posts");
        if (post.getDeletedAt() == null) throw new IllegalArgumentException("Post is not in the trash");
        post.restore();
        return postView(post, userId);
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.SERIALIZABLE)
    public PostView pinPost(Long userId, Long postId, boolean pinned) {
        Post post = ownedPost(userId, postId);
        if (post.isDraft()) throw new IllegalArgumentException("Drafts cannot be pinned");
        if (post.isRepost()) throw new IllegalArgumentException("Reposts cannot be pinned");
        if (pinned) {
            posts.findByAuthorIdAndDeletedAtIsNullAndDraftFalseOrderByPinnedDescPinnedAtDescCreatedAtDesc(userId)
                    .stream().filter(existing -> !existing.getId().equals(postId) && existing.isPinned())
                    .forEach(Post::unpin);
            post.pin();
        } else {
            post.unpin();
        }
        return postView(post, userId);
    }

    @Transactional(readOnly = true)
    public List<PostEngagementView> postLikes(Long postId) {
        publishedPost(postId);
        return likes.findTop100ByPostIdOrderByIdDesc(postId).stream()
                .map(like -> new PostEngagementView(view(like.getUser()), like.getCreatedAt(), null)).toList();
    }

    @Transactional(readOnly = true)
    public List<PostEngagementView> postReposts(Long postId) {
        Post original = publishedPost(postId);
        if (original.getRepostOf() != null) original = publishedPost(original.getRepostOf().getId());
        Long originalId = original.getId();
        return posts.findTop100ByRepostOfIdOrderByCreatedAtDesc(originalId).stream()
                .filter(repost -> repost.getDeletedAt() == null && !repost.isDraft())
                .map(repost -> new PostEngagementView(view(repost.getAuthor()), repost.getCreatedAt(),
                        repost.getContent().isBlank() ? null : repost.getContent())).toList();
    }

    private java.util.Set<String> mentionedUsernames(String content) {
        java.util.Set<String> names = new java.util.HashSet<>();
        if (content == null) return names;
        java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("(?<![A-Za-z0-9_])@([A-Za-z0-9_]{3,30})").matcher(content);
        while (matcher.find()) names.add(matcher.group(1).toLowerCase(java.util.Locale.ROOT));
        return names;
    }

    private void notifyMentions(String content, Long actorId, java.util.Set<String> alreadyMentioned) {
        for (String username : mentionedUsernames(content)) {
            if (alreadyMentioned.contains(username)) continue;
            users.findByUsernameIgnoreCase(username).filter(target -> target.isEnabled() && !target.getId().equals(actorId))
                    .ifPresent(target -> notify(target, user(actorId), "MENTION", "mentioned you in a post"));
        }
    }

    private Post publishedPost(Long postId) {
        Post post = posts.findById(postId).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        if (post.getDeletedAt() != null || post.isDraft()) throw new IllegalArgumentException("Post is not available");
        return post;
    }

    private Post ownedPost(Long userId, Long postId) {
        Post post = posts.findById(postId).orElseThrow(() -> new IllegalArgumentException("Post not found"));
        if (!post.getAuthor().getId().equals(userId)) throw new IllegalArgumentException("You can only manage your own posts");
        if (post.getDeletedAt() != null) throw new IllegalArgumentException("Post is in the trash");
        return post;
    }

    @Transactional
    public PostView repost(Long userId, Long postId, String quoteContent) {
        AppUser actor = user(userId);
        Post original = publishedPost(postId);
        ensureNotRestricted(userId, original.getAuthor().getId());
        if (original.getRepostOf() != null) original = publishedPost(original.getRepostOf().getId());
        if (original.getAuthor().getId().equals(userId))
            throw new IllegalArgumentException("You cannot repost your own post");
        if (posts.existsByAuthorIdAndRepostOfId(userId, original.getId()))
            throw new IllegalArgumentException("You have already reposted this post");
        String text = quoteContent == null ? "" : quoteContent.trim();
        if (text.length() > 2000) throw new IllegalArgumentException("Quote is too long");
        Post created = posts.save(new Post(actor, text, null, original));
        notify(original.getAuthor(), actor, text.isBlank() ? "REPOST" : "QUOTE", text.isBlank() ? "reposted your post" : "quoted your post");
        notifyMentions(text, userId, java.util.Set.of());
        return postView(created, userId);
    }

    @Transactional
    public boolean toggleLike(Long userId, Long postId) {
        AppUser actor = user(userId);
        Post post = publishedPost(postId);
        ensureNotBlocked(userId, post.getAuthor().getId());
        if (likes.existsByUserIdAndPostId(userId, postId)) {
            likes.deleteByUserIdAndPostId(userId, postId);
            return false;
        }
        likes.save(new PostLike(actor, post));
        if (!post.getAuthor().getId().equals(userId)) notify(post.getAuthor(), actor, "LIKE", "liked your post");
        return true;
    }

    @Transactional
    public CommentView comment(Long userId, Long postId, String content, Long parentId) {
        String normalized = validateCommentContent(content);
        AppUser actor = user(userId);
        Post post = publishedPost(postId);
        ensureNotRestricted(userId, post.getAuthor().getId());
        Comment parent = null;
        if (parentId != null) {
            parent = comments.findById(parentId).orElseThrow(() -> new IllegalArgumentException("Parent comment not found"));
            if (!parent.getPost().getId().equals(postId)) throw new IllegalArgumentException("Reply must belong to the same post");
            if (parent.isDeleted()) throw new IllegalArgumentException("Cannot reply to a deleted comment");
        }
        Comment saved = comments.save(new Comment(actor, post, parent, normalized));
        AppUser recipient = parent == null ? post.getAuthor() : parent.getAuthor();
        if (!recipient.getId().equals(userId)) notify(recipient, actor, "COMMENT", parent == null ? "commented on your post" : "replied to your comment");
        awardPoints(userId, "comment:" + saved.getId(), 2);
        return commentView(saved, userId);
    }

    @Transactional(readOnly = true)
    public List<CommentView> postComments(Long viewerId, Long postId) {
        Post post = publishedPost(postId);
        if (viewerId != null) ensureNotBlocked(viewerId, post.getAuthor().getId());
        return comments.findByPostIdOrderByCreatedAtAsc(postId).stream().map(c -> commentView(c, viewerId)).toList();
    }

    @Transactional
    public CommentView updateComment(Long userId, Long commentId, String content) {
        Comment comment = comments.findById(commentId).orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (!comment.getAuthor().getId().equals(userId)) throw new IllegalArgumentException("You can only edit your own comments");
        if (comment.isDeleted()) throw new IllegalArgumentException("Deleted comments cannot be edited");
        comment.edit(validateCommentContent(content));
        return commentView(comment, userId);
    }

    @Transactional
    public void deleteComment(Long userId, Long commentId) {
        Comment comment = comments.findById(commentId).orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        if (!comment.getAuthor().getId().equals(userId)) throw new IllegalArgumentException("You can only delete your own comments");
        if (!comment.isDeleted()) comment.redact();
    }

    @Transactional
    public Map<String, Object> toggleCommentReaction(Long userId, Long commentId, String requestedType) {
        String type = requestedType == null ? "" : requestedType.trim().toUpperCase(java.util.Locale.ROOT);
        if (!java.util.Set.of("LIKE", "LOVE", "LAUGH", "SUPPORT", "INSIGHTFUL").contains(type))
            throw new IllegalArgumentException("Unsupported reaction type");
        AppUser actor = user(userId);
        Comment comment = comments.findById(commentId).orElseThrow(() -> new IllegalArgumentException("Comment not found"));
        var existing = commentReactions.findByCommentIdAndUserId(commentId, userId);
        boolean active;
        if (existing.isPresent() && existing.get().getType().equals(type)) {
            commentReactions.delete(existing.get()); commentReactions.flush(); active = false;
        } else {
            existing.ifPresent(r -> { commentReactions.delete(r); commentReactions.flush(); });
            commentReactions.save(new CommentReaction(comment, actor, type)); active = true;
            if (!comment.getAuthor().getId().equals(userId)) notify(comment.getAuthor(), actor, "COMMENT", "reacted to your comment");
        }
        return Map.of("active", active, "type", type, "count", commentReactions.countByCommentIdAndType(commentId, type));
    }

    private String validateCommentContent(String content) {
        if (content == null || content.isBlank() || content.trim().length() > 600)
            throw new IllegalArgumentException("Comment must contain 1–600 characters");
        return content.trim();
    }

    private CommentView commentView(Comment comment, Long viewerId) {
        List<CommentReactionCount> summary = java.util.List.of("LIKE", "LOVE", "LAUGH", "SUPPORT", "INSIGHTFUL").stream()
                .map(type -> new CommentReactionCount(type, commentReactions.countByCommentIdAndType(comment.getId(), type)))
                .filter(item -> item.count() > 0).toList();
        String mine = viewerId == null ? null : commentReactions.findByCommentIdAndUserId(comment.getId(), viewerId).map(CommentReaction::getType).orElse(null);
        int depth = 0; Comment parent = comment.getParent();
        while (parent != null && depth < 8) { depth++; parent = parent.getParent(); }
        return new CommentView(comment.getId(), comment.getPost().getId(), comment.getParent() == null ? null : comment.getParent().getId(),
                depth, comment.isDeleted() ? "This comment was deleted" : comment.getContent(), comment.getCreatedAt(), comment.getEditedAt(),
                comment.isDeleted(), view(comment.getAuthor()), commentReactions.countByCommentId(comment.getId()), mine, summary);
    }

        @Transactional
    public Map<String, Object> toggleFollow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) throw new IllegalArgumentException("You cannot follow yourself");
        AppUser follower = user(followerId), target = user(followingId);
        ensureNotBlocked(followerId, followingId);
        if (follows.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            follows.deleteByFollowerIdAndFollowingId(followerId, followingId);
            return Map.of("following", false, "requested", false, "status", "NOT_FOLLOWING");
        }
        if ("PRIVATE".equalsIgnoreCase(target.getProfileVisibility())) {
            FollowRequest existing = followRequests.findByRequesterIdAndTargetId(followerId, followingId).orElse(null);
            if (existing != null && "PENDING".equals(existing.getStatus()))
                return Map.of("following", false, "requested", true, "status", "PENDING");
            if (existing == null) existing = new FollowRequest(follower, target);
            else existing.setStatus("PENDING");
            followRequests.save(existing);
            notify(target, follower, "FOLLOW_REQUEST", "requested to follow you");
            return Map.of("following", false, "requested", true, "status", "PENDING");
        }
        followRequests.findByRequesterIdAndTargetId(followerId, followingId).ifPresent(r -> r.setStatus("CANCELED"));
        follows.save(new Follow(follower, target));
        notify(target, follower, "FOLLOW", "started following you");
        awardPoints(followerId, "follow:" + followingId, 1);
        return Map.of("following", true, "requested", false, "status", "FOLLOWING");
    }

    @Transactional
    public void updateProfileVisibility(Long userId, String visibility) {
        String value = visibility == null ? "" : visibility.trim().toUpperCase(java.util.Locale.ROOT);
        if (!java.util.Set.of("PUBLIC", "PRIVATE").contains(value))
            throw new IllegalArgumentException("Profile visibility must be PUBLIC or PRIVATE");
        user(userId).setProfileVisibility(value);
    }

    @Transactional(readOnly = true)
    public String profileVisibility(Long userId) { return user(userId).getProfileVisibility(); }

    @Transactional(readOnly = true)
    public List<FollowRequestView> incomingFollowRequests(Long userId) {
        return followRequests.findByTargetIdAndStatusOrderByCreatedAtDesc(userId, "PENDING").stream()
                .map(r -> new FollowRequestView(r.getId(), r.getRequester().getId(), r.getRequester().getUsername(),
                        r.getRequester().getDisplayName(), r.getRequester().getAvatarUrl(), r.getCreatedAt(), r.getStatus())).toList();
    }

    @Transactional
    public void decideFollowRequest(Long userId, Long requestId, boolean accept) {
        FollowRequest request = followRequests.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Follow request not found"));
        if (!request.getTarget().getId().equals(userId)) throw new IllegalArgumentException("You cannot manage this request");
        if (!"PENDING".equals(request.getStatus())) throw new IllegalArgumentException("This request is no longer pending");
        if (accept) {
            if (!follows.existsByFollowerIdAndFollowingId(request.getRequester().getId(), userId)) {
                follows.save(new Follow(request.getRequester(), request.getTarget()));
                awardPoints(request.getRequester().getId(), "follow:" + userId, 1);
            }
            request.setStatus("ACCEPTED");
            notify(request.getRequester(), request.getTarget(), "FOLLOW_ACCEPTED", "accepted your follow request");
        } else request.setStatus("REJECTED");
    }

    @Transactional
    public void cancelFollowRequestToUser(Long requesterId, Long targetId) {
        FollowRequest request = followRequests.findByRequesterIdAndTargetId(requesterId, targetId)
                .orElseThrow(() -> new IllegalArgumentException("Follow request not found"));
        if ("PENDING".equals(request.getStatus())) request.setStatus("CANCELED");
    }

    @Transactional
    public void cancelFollowRequest(Long userId, Long requestId) {
        FollowRequest request = followRequests.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Follow request not found"));
        if (!request.getRequester().getId().equals(userId)) throw new IllegalArgumentException("You cannot cancel this request");
        if ("PENDING".equals(request.getStatus())) request.setStatus("CANCELED");
    }

@Transactional
    public void awardPoints(Long userId, String eventKey, int requestedPoints) {
        if (requestedPoints <= 0 || eventKey == null || eventKey.isBlank()) return;
        AppUser account = user(userId);
        if (rewardEvents.existsByUserIdAndEventKey(userId, eventKey)) return;
        java.time.LocalDateTime dayStart = java.time.LocalDate.now().atStartOfDay();
        long awardedToday = rewardEvents.sumPointsSince(userId, dayStart);
        int allowed = (int) Math.max(0, Math.min(requestedPoints, 50 - awardedToday));
        rewardEvents.save(new UserRewardEvent(account, eventKey, allowed));
        if (allowed > 0) account.addPoints(allowed);
    }

    @Transactional(readOnly = true)
    public GamificationSummary gamificationSummary(Long userId) {
        AppUser account = user(userId);
        int points = account.getPoints();
        int level = points / 100 + 1;
        int progress = points % 100;
        long postsCreated = rewardEvents.countByUserIdAndEventKeyStartingWith(userId, "post:");
        long commentsMade = rewardEvents.countByUserIdAndEventKeyStartingWith(userId, "comment:");
        long followsMade = rewardEvents.countByUserIdAndEventKeyStartingWith(userId, "follow:");
        List<AchievementView> achievements = List.of(
                achievement("first-post", "First Voice", "Publish your first post", postsCreated, 1, "✍️"),
                achievement("storyteller", "Storyteller", "Publish 10 posts", postsCreated, 10, "📝"),
                achievement("conversation-starter", "Conversation Starter", "Write 10 comments", commentsMade, 10, "💬"),
                achievement("connector", "Connector", "Follow 10 people", followsMade, 10, "🤝"),
                achievement("rising-star", "Rising Star", "Earn 100 points", points, 100, "⭐"),
                achievement("community-icon", "Community Icon", "Earn 500 points", points, 500, "🏆")
        );
        List<AppUser> ranked = users.findTop50ByEnabledTrueOrderByPointsDescCreatedAtAsc();
        long rank = 0;
        for (int i = 0; i < ranked.size(); i++) if (ranked.get(i).getId().equals(userId)) { rank = i + 1L; break; }
        if (rank == 0) rank = users.findAllByEnabledTrue().stream().filter(u -> u.getPoints() > points).count() + 1;
        return new GamificationSummary(points, level, levelTitle(level), 100 - progress, progress, rank, achievements);
    }

    @Transactional(readOnly = true)
    public List<LeaderboardEntry> gamificationLeaderboard() {
        List<AppUser> ranked = users.findTop50ByEnabledTrueOrderByPointsDescCreatedAtAsc();
        List<LeaderboardEntry> result = new java.util.ArrayList<>();
        for (int i = 0; i < ranked.size(); i++) {
            AppUser account = ranked.get(i);
            result.add(new LeaderboardEntry(i + 1, view(account), account.getPoints(), account.getPoints() / 100 + 1));
        }
        return result;
    }

    private AchievementView achievement(String code, String title, String description, long progress, long target, String icon) {
        return new AchievementView(code, title, description, progress >= target, Math.min(progress, target), target, icon);
    }

    private String levelTitle(int level) {
        if (level >= 10) return "Legend";
        if (level >= 7) return "Influencer";
        if (level >= 5) return "Creator";
        if (level >= 3) return "Contributor";
        return "Newcomer";
    }

    @Transactional(readOnly = true)
    public List<UserView> people() { return users.findAll().stream().map(this::view).toList(); }

    @Transactional
    public UserView updateProfile(Long userId, UpdateProfile request) {
        AppUser user = user(userId);
        String displayName = clean(request.displayName(), 80, "Display name", true);
        String bio = clean(request.bio(), 500, "Bio", false);
        String avatar = clean(request.avatarUrl(), 500, "Avatar URL", false);
        String cover = clean(request.coverUrl(), 500, "Cover URL", false);
        String website = clean(request.website(), 160, "Website", false);
        String location = clean(request.location(), 120, "Location", false);
        if (website != null && !website.isBlank() && !website.matches("(?i)https?://.{3,}"))
            throw new IllegalArgumentException("Website must start with http:// or https://");
        user.setDisplayName(displayName);
        user.setBio(bio);
        user.setAvatarUrl(avatar);
        user.setCoverUrl(cover);
        user.setWebsite(website);
        user.setLocation(location);
        return view(user);
    }

    private String clean(String value, int max, String field, boolean required) {
        String normalized = value == null ? null : value.trim();
        if (required && (normalized == null || normalized.isBlank()))
            throw new IllegalArgumentException(field + " is required");
        if (normalized != null && normalized.length() > max)
            throw new IllegalArgumentException(field + " must be " + max + " characters or fewer");
        return normalized == null || normalized.isBlank() ? null : normalized;
    }

    @Transactional(readOnly = true)
    public ProfileView profile(String username, Long viewerId) {
        AppUser target = users.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (viewerId != null && isBlockedEitherWay(viewerId, target.getId()))
            throw new IllegalArgumentException("This profile is unavailable");
        boolean following = viewerId != null && follows.existsByFollowerIdAndFollowingId(viewerId, target.getId());
        boolean requested = viewerId != null && followRequests.existsByRequesterIdAndTargetIdAndStatus(viewerId, target.getId(), "PENDING");
        boolean privateProfile = "PRIVATE".equalsIgnoreCase(target.getProfileVisibility()) && !following
                && (viewerId == null || !viewerId.equals(target.getId()));
        List<PostView> userPosts = privateProfile ? List.of()
                : posts.findByAuthorIdAndDeletedAtIsNullAndDraftFalseOrderByPinnedDescPinnedAtDescCreatedAtDesc(target.getId()).stream()
                    .map(post -> postView(post, viewerId)).toList();
        return new ProfileView(view(target), following, userPosts, privateProfile, requested);
    }

    @Transactional(readOnly = true)
    public List<UserView> profileFollowers(String username) {
        AppUser target = users.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return users.findAllById(follows.findFollowerIds(target.getId())).stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public List<UserView> profileFollowing(String username) {
        AppUser target = users.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User not found"));
        return users.findAllById(follows.findFollowingIds(target.getId())).stream().map(this::view).toList();
    }

    @Transactional(readOnly = true)
    public List<PostView> profileMedia(String username, Long viewerId) {
        AppUser target = users.findByUsername(username).orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!canViewProfile(viewerId, target)) return List.of();
        return posts.findByAuthorIdAndDeletedAtIsNullAndDraftFalseOrderByPinnedDescPinnedAtDescCreatedAtDesc(target.getId())
                .stream().filter(post -> post.getImageUrl() != null && !post.getImageUrl().isBlank())
                .map(post -> postView(post, viewerId)).toList();
    }

    @Transactional(readOnly = true)
    public SearchView search(String query, Long viewerId) {
        String q = query == null ? "" : query.trim();
        if (q.length() < 2) throw new IllegalArgumentException("Search query must contain at least 2 characters");
        if (q.length() > 80) throw new IllegalArgumentException("Search query is too long");
        String term = q.startsWith("#") ? q.substring(1) : q;
        List<UserView> matchingUsers = users.search(term).stream().limit(20).map(this::view).toList();
        List<PostView> matchingPosts = posts.findTop50ByDeletedAtIsNullAndDraftFalseAndContentContainingIgnoreCaseOrderByCreatedAtDesc(term).stream()
                .filter(post -> canViewProfile(viewerId, post.getAuthor())).limit(30)
                .map(post -> postView(post, viewerId)).toList();
        return new SearchView(matchingUsers, matchingPosts);
    }


    @Transactional(readOnly = true)
    public DiscoverView discover(String query, String type, String sort, Long viewerId) {
        String q = query == null ? "" : query.trim();
        if (q.length() > 80) throw new IllegalArgumentException("Search query is too long");
        String normalizedType = type == null ? "ALL" : type.trim().toUpperCase();
        String normalizedSort = sort == null ? "RECENT" : sort.trim().toUpperCase();
        if (!java.util.Set.of("ALL", "PEOPLE", "POSTS", "TAGS").contains(normalizedType))
            throw new IllegalArgumentException("Unsupported discovery type");
        if (!java.util.Set.of("RECENT", "POPULAR").contains(normalizedSort))
            throw new IllegalArgumentException("Unsupported discovery sort");

        List<UserView> matchingUsers = List.of();
        if ((normalizedType.equals("ALL") || normalizedType.equals("PEOPLE")) && q.length() >= 2) {
            matchingUsers = users.search(q.replaceFirst("^@", "")).stream().limit(30).map(this::view).toList();
        }

        final String term = q.startsWith("#") ? q.substring(1).toLowerCase(java.util.Locale.ROOT) : q.toLowerCase(java.util.Locale.ROOT);
        List<Post> candidates = (normalizedType.equals("ALL") || normalizedType.equals("POSTS") || normalizedType.equals("TAGS"))
                ? posts.findTop500ByDeletedAtIsNullAndDraftFalseOrderByCreatedAtDesc().stream()
                    .filter(post -> canViewProfile(viewerId, post.getAuthor())).toList() : List.of();
        java.util.stream.Stream<Post> stream = candidates.stream();
        if (!q.isBlank()) {
            stream = stream.filter(post -> normalizedType.equals("TAGS") || q.startsWith("#")
                    ? DiscoveryText.containsHashtag(post.getContent(), term)
                    : post.getContent().toLowerCase(java.util.Locale.ROOT).contains(term));
        }
        List<Post> selected = stream.limit(200).toList();
        if (normalizedSort.equals("POPULAR")) {
            selected = selected.stream().sorted(java.util.Comparator.comparingLong((Post post) -> likes.countByPostId(post.getId())).reversed()
                    .thenComparing(Post::getCreatedAt, java.util.Comparator.reverseOrder())).toList();
        }
        List<PostView> matchingPosts = (normalizedType.equals("ALL") || normalizedType.equals("POSTS") || normalizedType.equals("TAGS"))
                ? selected.stream().limit(30).map(post -> postView(post, viewerId)).toList() : List.of();

        java.util.Map<String, Long> tagCounts = new java.util.HashMap<>();
        for (Post post : posts.findTop500ByDeletedAtIsNullAndDraftFalseOrderByCreatedAtDesc()) {
            for (String tag : DiscoveryText.hashtags(post.getContent())) tagCounts.merge(tag, 1L, Long::sum);
        }
        List<TrendingTagView> trending = tagCounts.entrySet().stream()
                .sorted(java.util.Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(java.util.Map.Entry.comparingByKey()))
                .limit(10).map(entry -> new TrendingTagView(entry.getKey(), entry.getValue())).toList();
        return new DiscoverView(matchingUsers, matchingPosts, trending, normalizedType, normalizedSort);
    }

    @Transactional
    public MessageView sendMessage(Long senderId, Long recipientId, String content) {
        if (senderId.equals(recipientId)) throw new IllegalArgumentException("You cannot message yourself");
        if (content == null || content.isBlank() || content.length() > 2000)
            throw new IllegalArgumentException("Message must contain 1–2000 characters");
        AppUser sender = user(senderId), recipient = user(recipientId);
        ensureNotRestricted(senderId, recipientId);
        DirectMessage saved = messages.save(new DirectMessage(sender, recipient, content.trim()));
        notify(recipient, sender, "MESSAGE", "sent you a message");
        return messageView(saved);
    }

    @Transactional
    public MessageView updateMessage(Long senderId, Long messageId, String content) {
        if (content == null || content.isBlank() || content.trim().length() > 2000)
            throw new IllegalArgumentException("Message must contain 1–2000 characters");
        DirectMessage message = messages.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        if (!message.getSender().getId().equals(senderId))
            throw new IllegalArgumentException("You can only edit your own messages");
        if (message.isDeleted()) throw new IllegalArgumentException("Deleted messages cannot be edited");
        if (message.getSentAt().plusMinutes(15).isBefore(java.time.LocalDateTime.now()))
            throw new IllegalArgumentException("Messages can only be edited within 15 minutes");
        message.edit(content.trim());
        return messageView(message);
    }

    @Transactional
    public MessageView deleteMessage(Long senderId, Long messageId) {
        DirectMessage message = messages.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        if (!message.getSender().getId().equals(senderId))
            throw new IllegalArgumentException("You can only delete your own messages");
        if (!message.isDeleted()) message.deleteForEveryone();
        return messageView(message);
    }

    public void validateDirectInteraction(Long actorId, Long targetId) {
        user(actorId); user(targetId); ensureNotRestricted(actorId, targetId);
    }

    @Transactional
    public int markConversationRead(Long viewerId, Long otherUserId) {
        user(viewerId); user(otherUserId); ensureNotBlocked(viewerId, otherUserId);
        return messages.markConversationRead(otherUserId, viewerId);
    }

    @Transactional(readOnly = true)
    public List<MessageView> conversation(Long viewerId, Long otherUserId) {
        user(viewerId); user(otherUserId); ensureNotBlocked(viewerId, otherUserId);
        return messages.findBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderBySentAtAsc(
                viewerId, otherUserId, otherUserId, viewerId).stream().map(this::messageView).toList();
    }

    @Transactional
    public GroupView createGroup(Long ownerId, String name, String description, String kind, String visibility) {
        if (name == null || name.isBlank() || name.trim().length() > 80)
            throw new IllegalArgumentException("Group name must contain 1–80 characters");
        if (description != null && description.length() > 500)
            throw new IllegalArgumentException("Description must be 500 characters or fewer");
        String normalizedKind = "CHANNEL".equalsIgnoreCase(kind) ? "CHANNEL" : "GROUP";
        String normalizedVisibility = "PRIVATE".equalsIgnoreCase(visibility) ? "PRIVATE" : "PUBLIC";
        AppUser owner = user(ownerId);
        ChatGroup group = chatGroups.save(new ChatGroup(name.trim(), description == null ? null : description.trim(),
                normalizedKind, normalizedVisibility, owner));
        groupMembers.save(new ChatGroupMember(group, owner, "OWNER"));
        return groupView(group, ownerId);
    }

    @Transactional(readOnly = true)
    public List<GroupView> groups(Long viewerId) {
        return chatGroups.findAll().stream()
                .filter(group -> "PUBLIC".equals(group.getVisibility()) || (viewerId != null
                        && groupMembers.existsByGroupIdAndUserId(group.getId(), viewerId)))
                .map(group -> groupView(group, viewerId)).toList();
    }

    @Transactional
    public GroupView joinGroup(Long userId, Long groupId) {
        AppUser member = user(userId);
        ChatGroup group = chatGroups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        if (groupMembers.existsByGroupIdAndUserId(groupId, userId)) return groupView(group, userId);
        if ("PRIVATE".equals(group.getVisibility())) {
            CommunityJoinRequest existing = joinRequests.findByGroupIdAndUserId(groupId, userId).orElse(null);
            if (existing == null) joinRequests.save(new CommunityJoinRequest(group, member));
            else if (!"PENDING".equals(existing.getStatus())) existing.setStatus("PENDING");
            return groupView(group, userId);
        }
        groupMembers.save(new ChatGroupMember(group, member, "MEMBER"));
        return groupView(group, userId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> pendingGroupRequests(Long actorId, Long groupId) {
        requireGroupAdministrator(actorId, groupId);
        return joinRequests.findByGroupIdAndStatusOrderByCreatedAtAsc(groupId, "PENDING").stream().map(r -> {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("id", r.getId()); item.put("userId", r.getUser().getId());
            item.put("username", r.getUser().getUsername()); item.put("displayName", r.getUser().getDisplayName());
            item.put("createdAt", r.getCreatedAt()); return item;
        }).toList();
    }

    @Transactional
    public void decideGroupRequest(Long actorId, Long groupId, Long requestId, boolean approve) {
        ChatGroup group = requireGroupAdministrator(actorId, groupId);
        CommunityJoinRequest request = joinRequests.findById(requestId)
                .filter(r -> r.getGroup().getId().equals(groupId) && "PENDING".equals(r.getStatus()))
                .orElseThrow(() -> new IllegalArgumentException("Pending request not found"));
        if (approve && !groupMembers.existsByGroupIdAndUserId(groupId, request.getUser().getId()))
            groupMembers.save(new ChatGroupMember(group, request.getUser(), "MEMBER"));
        request.setStatus(approve ? "APPROVED" : "REJECTED");
    }

    private ChatGroup requireGroupAdministrator(Long actorId, Long groupId) {
        ChatGroup group = chatGroups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Community not found"));
        ChatGroupMember actor = groupMembers.findByGroupIdAndUserId(groupId, actorId)
                .orElseThrow(() -> new IllegalArgumentException("You are not a member of this community"));
        if (!List.of("OWNER", "ADMIN", "MODERATOR").contains(actor.getRole()))
            throw new IllegalArgumentException("Moderator permission required");
        return group;
    }

    @Transactional
    public GroupView inviteGroupMember(Long actorId, Long groupId, String username) {
        ChatGroup group = chatGroups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        ChatGroupMember actorMembership = groupMembers.findByGroupIdAndUserId(groupId, actorId)
                .orElseThrow(() -> new IllegalArgumentException("You are not a member of this community"));
        if (!List.of("OWNER", "ADMIN", "MODERATOR").contains(actorMembership.getRole()))
            throw new IllegalArgumentException("Only community administrators can invite members");
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username is required");
        AppUser invited = users.findByUsername(username.trim())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!groupMembers.existsByGroupIdAndUserId(groupId, invited.getId()))
            groupMembers.save(new ChatGroupMember(group, invited, "MEMBER"));
        return groupView(group, actorId);
    }

    @Transactional
    public void removeGroupMember(Long actorId, Long groupId, Long targetUserId) {
        ChatGroup group = chatGroups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        ChatGroupMember actor = groupMembers.findByGroupIdAndUserId(groupId, actorId)
                .orElseThrow(() -> new IllegalArgumentException("You are not a member of this community"));
        ChatGroupMember target = groupMembers.findByGroupIdAndUserId(groupId, targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        if (!List.of("OWNER", "ADMIN", "MODERATOR").contains(actor.getRole()))
            throw new IllegalArgumentException("Only community administrators can remove members");
        if ("OWNER".equals(target.getRole())) throw new IllegalArgumentException("The owner cannot be removed");
        if ("ADMIN".equals(target.getRole()) && !"OWNER".equals(actor.getRole()))
            throw new IllegalArgumentException("Only the owner can remove an administrator");
        groupMembers.deleteByGroupIdAndUserId(groupId, targetUserId);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> groupMembers(Long actorId, Long groupId) {
        requireGroupMember(actorId, groupId);
        return groupMembers.findByGroupId(groupId).stream().map(m -> {
            Map<String, Object> item = new java.util.LinkedHashMap<>();
            item.put("userId", m.getUser().getId()); item.put("username", m.getUser().getUsername());
            item.put("displayName", m.getUser().getDisplayName()); item.put("role", m.getRole());
            item.put("joinedAt", m.getJoinedAt()); return item;
        }).toList();
    }

    @Transactional
    public void updateGroupMemberRole(Long actorId, Long groupId, Long targetUserId, String requestedRole) {
        ChatGroup group = chatGroups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        ChatGroupMember actor = groupMembers.findByGroupIdAndUserId(groupId, actorId)
                .orElseThrow(() -> new IllegalArgumentException("You are not a member of this community"));
        if (!"OWNER".equals(actor.getRole())) throw new IllegalArgumentException("Only the owner can manage member roles");
        ChatGroupMember target = groupMembers.findByGroupIdAndUserId(groupId, targetUserId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        if ("OWNER".equals(target.getRole())) throw new IllegalArgumentException("Owner role cannot be changed here");
        String role = requestedRole == null ? "" : requestedRole.trim().toUpperCase(java.util.Locale.ROOT);
        if (!List.of("ADMIN", "MODERATOR", "MEMBER").contains(role)) throw new IllegalArgumentException("Invalid community role");
        target.setRole(role);
    }

    @Transactional
    public GroupMessageView pinGroupMessage(Long actorId, Long groupId, Long messageId, boolean pinned) {
        requireGroupAdministrator(actorId, groupId);
        GroupMessage message = groupMessages.findByIdAndGroupId(messageId, groupId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        if (message.isDeleted()) throw new IllegalArgumentException("Deleted messages cannot be pinned");
        message.setPinned(pinned);
        return groupMessageView(message);
    }

    @Transactional
    public void leaveGroup(Long userId, Long groupId) {
        ChatGroup group = chatGroups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        ChatGroupMember membership = groupMembers.findByGroupIdAndUserId(groupId, userId)
                .orElseThrow(() -> new IllegalArgumentException("You are not a member of this community"));
        if ("OWNER".equals(membership.getRole()))
            throw new IllegalArgumentException("The owner cannot leave. Transfer ownership or delete the community first.");
        groupMembers.deleteByGroupIdAndUserId(groupId, userId);
    }

    @Transactional(readOnly = true)
    public List<GroupMessageView> groupConversation(Long userId, Long groupId) {
        requireGroupMember(userId, groupId);
        return groupMessages.findTop100ByGroupIdOrderBySentAtAsc(groupId).stream().map(this::groupMessageView).toList();
    }

    @Transactional
    public GroupMessageView sendGroupMessage(Long senderId, Long groupId, String content) {
        ChatGroup group = requireGroupMember(senderId, groupId);
        ChatGroupMember membership = groupMembers.findByGroupIdAndUserId(groupId, senderId).orElseThrow();
        if ("CHANNEL".equals(group.getKind()) && !List.of("OWNER", "ADMIN", "MODERATOR").contains(membership.getRole()))
            throw new IllegalArgumentException("Only channel administrators can publish messages");
        if (content == null || content.isBlank() || content.length() > 2000)
            throw new IllegalArgumentException("Message must contain 1–2000 characters");
        GroupMessage saved = groupMessages.save(new GroupMessage(group, user(senderId), content.trim()));
        return groupMessageView(saved);
    }

    @Transactional
    public GroupMessageView editGroupMessage(Long userId, Long groupId, Long messageId, String content) {
        requireGroupMember(userId, groupId);
        if (content == null || content.isBlank() || content.length() > 2000)
            throw new IllegalArgumentException("Message must contain 1–2000 characters");
        GroupMessage message = groupMessages.findByIdAndGroupId(messageId, groupId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        if (!message.getSender().getId().equals(userId)) throw new IllegalArgumentException("You can only edit your own messages");
        if (message.isDeleted()) throw new IllegalArgumentException("Deleted messages cannot be edited");
        message.edit(content.trim());
        return groupMessageView(message);
    }

    @Transactional
    public GroupMessageView deleteGroupMessage(Long userId, Long groupId, Long messageId) {
        ChatGroup group = requireGroupMember(userId, groupId);
        GroupMessage message = groupMessages.findByIdAndGroupId(messageId, groupId)
                .orElseThrow(() -> new IllegalArgumentException("Message not found"));
        ChatGroupMember membership = groupMembers.findByGroupIdAndUserId(groupId, userId).orElseThrow();
        if (!message.getSender().getId().equals(userId) && !List.of("OWNER", "ADMIN", "MODERATOR").contains(membership.getRole()))
            throw new IllegalArgumentException("You cannot delete this message");
        message.redact();
        return groupMessageView(message);
    }

    @Transactional(readOnly = true)
    public List<Long> groupMemberIds(Long groupId) {
        return groupMembers.findByGroupId(groupId).stream().map(m -> m.getUser().getId()).toList();
    }

    private ChatGroup requireGroupMember(Long userId, Long groupId) {
        user(userId);
        ChatGroup group = chatGroups.findById(groupId).orElseThrow(() -> new IllegalArgumentException("Group not found"));
        if (!groupMembers.existsByGroupIdAndUserId(groupId, userId))
            throw new IllegalArgumentException("Join this community to view its messages");
        return group;
    }

    private GroupView groupView(ChatGroup group, Long viewerId) {
        ChatGroupMember membership = viewerId == null ? null : groupMembers.findByGroupIdAndUserId(group.getId(), viewerId).orElse(null);
        return new GroupView(group.getId(), group.getName(), group.getDescription(), group.getKind(),
                group.getVisibility(), group.getOwner().getId(), group.getOwner().getUsername(),
                groupMembers.countByGroupId(group.getId()), membership != null,
                membership == null ? null : membership.getRole());
    }

    private GroupMessageView groupMessageView(GroupMessage message) {
        return new GroupMessageView(message.getId(), message.getGroup().getId(), message.getSender().getId(),
                message.getSender().getUsername(), message.getContent(), message.getSentAt(),
                message.isEdited(), message.isDeleted(), message.isPinned());
    }

    private MessageView messageView(DirectMessage message) {
        return new MessageView(message.getId(), message.getSender().getId(), message.getSender().getUsername(),
                message.getRecipient().getId(), message.isDeleted() ? "This message was deleted" : message.getContent(),
                message.getSentAt(), message.getReadAt(), message.getEditedAt(), message.isDeleted());
    }

    @Transactional(readOnly = true)
    public List<NotificationView> notifications(Long userId) {
        return notifications.findTop50ByRecipientIdOrderByCreatedAtDesc(userId).stream().map(n ->
                new NotificationView(n.getId(), n.getType(), n.getMessage(), n.getActor().getUsername(), n.getCreatedAt(), n.isRead())).toList();
    }

    public long unreadNotificationCount(Long userId) { return notifications.countByRecipientIdAndReadFalse(userId); }

    @Transactional
    public void markNotificationsRead(Long userId) {
        notifications.findTop50ByRecipientIdOrderByCreatedAtDesc(userId).forEach(n -> {
            if (!n.isRead()) n.markRead();
        });
    }

    @Transactional
    public void markNotificationRead(Long userId, Long notificationId) {
        Notification item = notifications.findByIdAndRecipientId(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        item.markRead();
    }

    @Transactional
    public void deleteNotification(Long userId, Long notificationId) {
        Notification item = notifications.findByIdAndRecipientId(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notifications.delete(item);
    }

    @Transactional
    public void clearNotifications(Long userId) { notifications.deleteByRecipientId(userId); }

    @Transactional(readOnly = true)
    public NotificationPreference notificationPreference(Long userId) {
        return notificationPreferences.findById(userId).orElseGet(() -> new NotificationPreference(userId));
    }

    @Transactional
    public NotificationPreference updateNotificationPreference(Long userId, boolean likes, boolean comments, boolean follows, boolean messages, boolean other) {
        NotificationPreference preference = notificationPreferences.findById(userId).orElseGet(() -> new NotificationPreference(userId));
        preference.update(likes, comments, follows, messages, other);
        return notificationPreferences.save(preference);
    }

    @Transactional
    public void reportPost(Long reporterId, Long postId, String reason) {
        if (reason == null || reason.isBlank() || reason.length() > 500)
            throw new IllegalArgumentException("Please provide a reason (up to 500 characters)");
        AppUser reporter = user(reporterId);
        Post post = publishedPost(postId);
        if (reports.existsByReporterIdAndPostIdAndStatus(reporterId, postId, "OPEN"))
            throw new IllegalArgumentException("You have already reported this post");
        reports.save(new ContentReport(reporter, post, reason.trim()));
    }

    @Transactional(readOnly = true)
    public List<ReportView> openReports() {
        return reports.findAllByStatusOrderByCreatedAtDesc("OPEN").stream().map(r -> new ReportView(r.getId(), r.getPost().getId(),
                r.getPost().getContent(), r.getReporter().getUsername(), r.getReason(), r.getStatus(), r.getCreatedAt())).toList();
    }

    @Transactional
    public void resolveReport(Long actorId, Long reportId, String status) {
        if (!List.of("RESOLVED", "DISMISSED").contains(status)) throw new IllegalArgumentException("Invalid report status");
        ContentReport report = reports.findById(reportId).orElseThrow(() -> new IllegalArgumentException("Report not found"));
        report.setStatus(status);
        AppUser actor = user(actorId);
        AppUser target = report.getPost().getAuthor();
        auditLogs.save(new AdminAuditLog(actor.getId(), actor.getUsername(), target.getId(), target.getUsername(),
                "REPORT_" + status, "Report #" + reportId + " — " + report.getReason()));
    }


    @Transactional
    public StoryView createStory(Long userId, String mediaUrl, String caption) {
        if (mediaUrl == null || !mediaUrl.matches("/uploads/[a-fA-F0-9-]{36}\\.(jpg|png|webp|gif|mp4|webm)"))
            throw new IllegalArgumentException("Upload media before creating a story");
        if (caption != null && caption.length() > 300)
            throw new IllegalArgumentException("Story caption must be 300 characters or fewer");
        Story story = stories.save(new Story(user(userId), mediaUrl, caption == null ? null : caption.trim()));
        return storyView(story);
    }

    @Transactional(readOnly = true)
    public List<StoryView> activeStories() {
        return activeStories(null);
    }

    @Transactional(readOnly = true)
    public List<StoryView> activeStories(Long viewerId) {
        return stories.findAllByExpiresAtAfterOrderByCreatedAtDesc(java.time.LocalDateTime.now())
                .stream().filter(st -> {
                    Long authorId = st.getAuthor().getId();
                    boolean owner = viewerId != null && authorId.equals(viewerId);
                    boolean follower = viewerId != null && follows.existsByFollowerIdAndFollowingId(viewerId, authorId);
                    if (viewerId != null && isBlockedEitherWay(viewerId, authorId)) return false;
                    boolean privateProfile = "PRIVATE".equalsIgnoreCase(st.getAuthor().getProfileVisibility());
                    if (privateProfile && !owner && !follower) return false;
                    return owner || follower || "PUBLIC".equals(st.getAudience()) || "FOLLOWERS".equals(st.getAudience()) && follower;
                })
                .map(this::storyView).toList();
    }

    @Transactional(readOnly = true)
    public List<StoryView> storyArchive(Long userId) {
        return stories.findAllByAuthorIdOrderByCreatedAtDesc(userId).stream().map(this::storyView).toList();
    }

    @Transactional(readOnly = true)
    public List<UserView> storyViewers(Long userId, Long storyId) {
        Story story = stories.findByIdAndAuthorId(storyId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Story not found or not yours"));
        return story.getViewerIds().stream().map(users::findById)
                .flatMap(java.util.Optional::stream).map(this::view).toList();
    }

    @Transactional
    public StoryView reactToStory(Long userId, Long storyId, String reaction) {
        Story story = stories.findById(storyId)
                .filter(st -> st.getExpiresAt().isAfter(java.time.LocalDateTime.now()))
                .orElseThrow(() -> new IllegalArgumentException("Story not found or expired"));
        if ("FOLLOWERS".equals(story.getAudience()) && !story.getAuthor().getId().equals(userId)
                && !follows.existsByFollowerIdAndFollowingId(userId, story.getAuthor().getId()))
            throw new IllegalArgumentException("This story is not available to you");
        ensureNotRestricted(userId, story.getAuthor().getId());
        story.react(userId, reaction);
        notify(story.getAuthor(), user(userId), "STORY_REACTION", "reacted to your story");
        return storyView(story);
    }

    @Transactional
    public StoryView setStoryAudience(Long userId, Long storyId, String audience) {
        Story story = stories.findByIdAndAuthorId(storyId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Story not found or not yours"));
        story.setAudience(audience == null ? "" : audience.trim().toUpperCase(java.util.Locale.ROOT));
        return storyView(story);
    }

    @Transactional
    public StoryView setStoryHighlight(Long userId, Long storyId, boolean highlighted) {
        Story story = stories.findByIdAndAuthorId(storyId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Story not found or not yours"));
        story.setHighlighted(highlighted);
        return storyView(story);
    }

    @Transactional(readOnly = true)
    public List<StoryView> storyHighlights(Long userId, Long viewerId) {
        boolean owner = userId.equals(viewerId);
        boolean follower = viewerId != null && follows.existsByFollowerIdAndFollowingId(viewerId, userId);
        AppUser author = user(userId);
        if (viewerId != null && isBlockedEitherWay(viewerId, userId)) return List.of();
        if ("PRIVATE".equalsIgnoreCase(author.getProfileVisibility()) && !owner && !follower) return List.of();
        return stories.findAllByAuthorIdAndHighlightedTrueOrderByCreatedAtDesc(userId).stream()
                .filter(st -> "PUBLIC".equals(st.getAudience()) || owner
                        || ("FOLLOWERS".equals(st.getAudience()) && follower))
                .map(this::storyView).toList();
    }

    @Transactional
    public StoryView registerStoryView(Long viewerId, Long storyId) {
        Story story = stories.findById(storyId)
                .filter(s -> s.getExpiresAt().isAfter(java.time.LocalDateTime.now()))
                .orElseThrow(() -> new IllegalArgumentException("Story not found or expired"));
        Long authorId = story.getAuthor().getId();
        if (viewerId != null && isBlockedEitherWay(viewerId, authorId))
            throw new IllegalArgumentException("This story is not available to you");
        boolean owner = viewerId != null && authorId.equals(viewerId);
        boolean follower = viewerId != null && follows.existsByFollowerIdAndFollowingId(viewerId, authorId);
        if (("PRIVATE".equalsIgnoreCase(story.getAuthor().getProfileVisibility()) && !owner && !follower)
                || ("FOLLOWERS".equals(story.getAudience()) && !owner && !follower))
            throw new IllegalArgumentException("This story is not available to you");
        story.registerView(viewerId);
        return storyView(story);
    }

    @Transactional
    public void deleteStory(Long userId, Long storyId) {
        Story story = stories.findByIdAndAuthorId(storyId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Story not found or you do not own it"));
        stories.delete(story);
    }

    @Transactional
    public MessageView replyToStory(Long senderId, Long storyId, String content) {
        Story story = stories.findById(storyId)
                .filter(st -> st.getExpiresAt().isAfter(java.time.LocalDateTime.now()))
                .orElseThrow(() -> new IllegalArgumentException("Story not found or expired"));
        Long authorId = story.getAuthor().getId();
        ensureNotRestricted(senderId, authorId);
        boolean owner = senderId.equals(authorId);
        boolean follower = follows.existsByFollowerIdAndFollowingId(senderId, authorId);
        if (("PRIVATE".equalsIgnoreCase(story.getAuthor().getProfileVisibility()) && !owner && !follower)
                || ("FOLLOWERS".equals(story.getAudience()) && !owner && !follower))
            throw new IllegalArgumentException("This story is not available to you");
        if (content == null || content.isBlank() || content.length() > 1900)
            throw new IllegalArgumentException("Reply must contain 1–1900 characters");
        return sendMessage(senderId, story.getAuthor().getId(), "Reply to story: " + content.trim());
    }

    @Transactional
    public void purgeExpiredStories() {
        // Expired stories remain available in the owner's archive; retention cleanup is intentionally disabled.
    }

    @Transactional(readOnly = true)
    public List<AdminUserView> adminUsers() {
        return users.findAllByOrderByCreatedAtDesc().stream()
                .map(u -> new AdminUserView(u.getId(), u.getUsername(), u.getDisplayName(),
                        u.getRole(), u.isEmailVerified(), u.isEnabled(), u.getCreatedAt()))
                .toList();
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.SERIALIZABLE)
    public void setAdminUserEnabled(Long actorId, Long targetId, boolean enabled, String reason) {
        AppUser actor = user(actorId);
        AppUser target = user(targetId);
        if (actorId.equals(targetId) && !enabled) throw new IllegalArgumentException("You cannot suspend your own administrator account");
        if (!enabled) {
            if ("ADMIN".equals(target.getRole()) && users.countByRoleAndEnabledTrue("ADMIN") <= 1)
                throw new IllegalArgumentException("The last active administrator cannot be suspended");
            String normalized = reason == null ? "" : reason.trim();
            if (normalized.isBlank() || normalized.length() > 500)
                throw new IllegalArgumentException("A suspension reason of 1–500 characters is required");
            target.suspend(normalized);
            userSessions.revokeAll(targetId);
            auditLogs.save(new AdminAuditLog(actor.getId(), actor.getUsername(), target.getId(), target.getUsername(),
                    "USER_SUSPENDED", normalized));
        } else {
            target.activate();
            auditLogs.save(new AdminAuditLog(actor.getId(), actor.getUsername(), target.getId(), target.getUsername(),
                    "USER_ACTIVATED", "Account reactivated"));
        }
    }

    @Transactional(isolation = org.springframework.transaction.annotation.Isolation.SERIALIZABLE)
    public void changeAdminUserRole(Long actorId, Long targetId, String requestedRole) {
        AppUser actor = user(actorId);
        AppUser target = user(targetId);
        String role = requestedRole == null ? "" : requestedRole.trim().toUpperCase(java.util.Locale.ROOT);
        if (!List.of("USER", "MODERATOR", "SUPPORT", "ADMIN").contains(role))
            throw new IllegalArgumentException("Role must be USER, MODERATOR, SUPPORT or ADMIN");
        if (actorId.equals(targetId) && !"ADMIN".equals(role))
            throw new IllegalArgumentException("You cannot remove your own administrator role");
        if ("ADMIN".equals(target.getRole()) && !"ADMIN".equals(role)
                && users.countByRoleAndEnabledTrue("ADMIN") <= 1)
            throw new IllegalArgumentException("The last active administrator cannot be demoted");
        String previous = target.getRole();
        target.setRole(role);
        auditLogs.save(new AdminAuditLog(actor.getId(), actor.getUsername(), target.getId(), target.getUsername(),
                "ROLE_CHANGED", previous + " -> " + role));
    }

    @Transactional(readOnly = true)
    public List<AdminAuditLogView> adminAuditLogs() {
        return auditLogs.findTop100ByOrderByCreatedAtDesc().stream()
                .map(a -> new AdminAuditLogView(a.getId(), a.getActorUsername(), a.getTargetUsername(),
                        a.getAction(), a.getDetails(), a.getCreatedAt())).toList();
    }

    public Map<String, Long> adminMetrics() {
        return Map.of("users", users.count(), "posts", posts.count(), "activeStories",
                stories.countByExpiresAtAfter(java.time.LocalDateTime.now()), "openReports",
                reports.countByStatus("OPEN"));
    }

    private StoryView storyView(Story story) {
        AppUser author = story.getAuthor();
        return new StoryView(story.getId(), story.getMediaUrl(), story.getCaption(), story.getCreatedAt(),
                story.getExpiresAt(), author.getId(), author.getUsername(), author.getDisplayName(), story.getViewCount(),
                story.getAudience(), story.isHighlighted(), story.getReactions().size());
    }

    private void notify(AppUser recipient, AppUser actor, String type, String message) {
        NotificationPreference preference = notificationPreferences.findById(recipient.getId()).orElse(null);
        if (preference == null || preference.allows(type)) {
            Notification saved = notifications.save(new Notification(recipient, actor, type, message));
            var view = new NotificationView(saved.getId(), saved.getType(), saved.getMessage(),
                    saved.getActor().getUsername(), saved.getCreatedAt(), saved.isRead());
            eventPublisher.publishEvent(new com.ashkan.social.events.NotificationCreatedEvent(recipient.getId(), view));
        }
    }
}
