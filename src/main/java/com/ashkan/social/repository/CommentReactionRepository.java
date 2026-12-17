package com.ashkan.social.repository;

import com.ashkan.social.model.CommentReaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CommentReactionRepository extends JpaRepository<CommentReaction, Long> {
    Optional<CommentReaction> findByCommentIdAndUserId(Long commentId, Long userId);
    long countByCommentIdAndType(Long commentId, String type);
    List<CommentReaction> findByCommentId(Long commentId);
    long countByCommentId(Long commentId);
}
