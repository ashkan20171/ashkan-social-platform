package com.ashkan.social.repository;
import com.ashkan.social.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CommentRepository extends JpaRepository<Comment, Long> {
    @org.springframework.data.jpa.repository.Query("select c.post.id, count(c) from Comment c where c.post.id in :ids and c.deleted = false group by c.post.id")
    java.util.List<Object[]> countForPosts(@org.springframework.data.repository.query.Param("ids") java.util.Collection<Long> ids);
    List<Comment> findByPostIdOrderByCreatedAtAsc(Long postId);
    List<Comment> findByPostIdAndParentIsNullOrderByCreatedAtAsc(Long postId);
    long countByPostId(Long postId);
}
