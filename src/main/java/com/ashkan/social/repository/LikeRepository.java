package com.ashkan.social.repository;
import com.ashkan.social.model.PostLike;
import org.springframework.data.jpa.repository.JpaRepository;
public interface LikeRepository extends JpaRepository<PostLike, Long> {
 @org.springframework.data.jpa.repository.Query("select l.post.id, count(l) from PostLike l where l.post.id in :ids group by l.post.id")
 java.util.List<Object[]> countForPosts(@org.springframework.data.repository.query.Param("ids") java.util.Collection<Long> ids);
 boolean existsByUserIdAndPostId(Long userId, Long postId);
 long countByPostId(Long postId);
 java.util.List<com.ashkan.social.model.PostLike> findTop100ByUserIdOrderByIdDesc(Long userId);
 java.util.List<com.ashkan.social.model.PostLike> findTop100ByPostIdOrderByIdDesc(Long postId);
 void deleteByUserIdAndPostId(Long userId, Long postId);
}
