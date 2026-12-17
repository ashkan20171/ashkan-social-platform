package com.ashkan.social.dto;
import java.time.LocalDateTime;
import java.util.List;
public final class ApiDtos {
 private ApiDtos() {}
 public record UserView(Long id, String username, String displayName, String bio, String avatarUrl, String coverUrl, String website, String location, long followers, long following, String role) {}
 public record UpdateProfile(String displayName, String bio, String avatarUrl, String coverUrl, String website, String location) {}
 public record ProfileView(UserView user, boolean following, List<PostView> posts, boolean privateProfile, boolean requested) {}
 public record PrivacySettings(String profileVisibility) {}
 public record RelationshipUserView(Long id, String username, String displayName, String avatarUrl, LocalDateTime createdAt) {}
 public record FollowRequestView(Long id, Long requesterId, String requesterUsername, String requesterDisplayName, String requesterAvatarUrl, LocalDateTime createdAt, String status) {}
 public record SearchView(List<UserView> users, List<PostView> posts) {}
 public record TrendingTagView(String tag, long posts) {}
 public record DiscoverView(List<UserView> users, List<PostView> posts, List<TrendingTagView> trending, String type, String sort) {}
 public record SharedPostView(Long id, String content, String imageUrl, LocalDateTime createdAt, UserView author) {}
 public record PostView(Long id, String content, String imageUrl, LocalDateTime createdAt, UserView author, long likes, boolean liked, long comments, boolean repost, long reposts, SharedPostView sharedPost, boolean draft, boolean pinned, LocalDateTime editedAt) {}
 public record FeedPage(List<PostView> items, Long nextCursor, boolean hasMore, String mode) {}
 public record RecommendedUserView(UserView user, int mutualConnections, String reason) {}
 public record AchievementView(String code, String title, String description, boolean unlocked, long progress, long target, String icon) {}
 public record LeaderboardEntry(int rank, UserView user, int points, int level) {}
 public record GamificationSummary(int points, int level, String levelTitle, int pointsToNextLevel, int progressPercent, long rank, List<AchievementView> achievements) {}
 public record AuthRequest(String username, String password, String email, String displayName) {}
 public record CreatePost(String content, String imageUrl) {}
 public record UpdatePost(String content, String imageUrl) {}
 public record PinPost(boolean pinned) {}
 public record PostEngagementView(UserView user, LocalDateTime createdAt, String quote) {}
 public record CreateRepost(String content) {}
 public record CreateComment(String content, Long parentId) {}
 public record UpdateComment(String content) {}
 public record CreateCommentReaction(String type) {}
 public record CommentReactionCount(String type, long count) {}
 public record CommentView(Long id, Long postId, Long parentId, int depth, String content, LocalDateTime createdAt, LocalDateTime editedAt, boolean deleted, UserView author, long reactions, String myReaction, List<CommentReactionCount> reactionSummary) {}
 public record CreateMessage(String content) {}
 public record UpdateMessage(String content) {}
 public record CreateGroup(String name, String description, String kind, String visibility) {}
 public record InviteMember(String username) {}
 public record GroupView(Long id, String name, String description, String kind, String visibility, Long ownerId, String ownerUsername, long members, boolean joined, String viewerRole) {}
 public record GroupMessageView(Long id, Long groupId, Long senderId, String senderUsername, String content, java.time.LocalDateTime sentAt, boolean edited, boolean deleted, boolean pinned) {}
 public record CreateReport(String reason) {}
 public record CreateStory(String mediaUrl, String caption) {}
 public record MessageView(Long id, Long senderId, String senderUsername, Long recipientId, String content,
                           LocalDateTime sentAt, LocalDateTime readAt, LocalDateTime editedAt, boolean deleted) {}
 public record NotificationView(Long id, String type, String message, String actorUsername, LocalDateTime createdAt, boolean read) {}
 public record AdminUserView(Long id, String username, String displayName, String role, boolean emailVerified, boolean enabled, LocalDateTime createdAt) {}
 public record AdminAuditLogView(Long id, String actorUsername, String targetUsername, String action, String details, LocalDateTime createdAt) {}
 public record ReportView(Long id, Long postId, String postContent, String reporter, String reason, String status, LocalDateTime createdAt) {}
}
