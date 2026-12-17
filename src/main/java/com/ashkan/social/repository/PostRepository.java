package com.ashkan.social.repository;

import com.ashkan.social.model.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findAllByOrderByCreatedAtDesc();
    List<Post> findByDeletedAtIsNullAndDraftFalseOrderByCreatedAtDesc();
    List<Post> findTop500ByOrderByCreatedAtDesc();
    List<Post> findByAuthorIdOrderByCreatedAtDesc(Long authorId);
    List<Post> findTop50ByContentContainingIgnoreCaseOrderByCreatedAtDesc(String query);

    List<Post> findByAuthorIdAndDeletedAtIsNullAndDraftFalseOrderByPinnedDescPinnedAtDescCreatedAtDesc(Long authorId);
    List<Post> findByAuthorIdAndDeletedAtIsNullAndDraftTrueOrderByCreatedAtDesc(Long authorId);
    List<Post> findByAuthorIdAndDeletedAtIsNotNullOrderByDeletedAtDesc(Long authorId);
    List<Post> findByAuthorIdAndDeletedAtIsNullAndDraftFalseOrderByCreatedAtDesc(Long authorId);
    List<Post> findTop50ByDeletedAtIsNullAndDraftFalseAndContentContainingIgnoreCaseOrderByCreatedAtDesc(String query);
    List<Post> findTop500ByDeletedAtIsNullAndDraftFalseOrderByCreatedAtDesc();

    Page<Post> findByDeletedAtIsNullAndDraftFalseAndIdLessThanOrderByIdDesc(Long beforeId, Pageable pageable);
    Page<Post> findByDeletedAtIsNullAndDraftFalseOrderByIdDesc(Pageable pageable);
    Page<Post> findByAuthorIdInAndDeletedAtIsNullAndDraftFalseAndIdLessThanOrderByIdDesc(List<Long> authorIds, Long beforeId, Pageable pageable);
    Page<Post> findByAuthorIdInAndDeletedAtIsNullAndDraftFalseOrderByIdDesc(List<Long> authorIds, Pageable pageable);

    long countByRepostOfId(Long postId);
    @org.springframework.data.jpa.repository.Query("select p.repostOf.id, count(p) from Post p where p.repostOf.id in :ids and p.deletedAt is null and p.draft = false group by p.repostOf.id")
    List<Object[]> countRepostsForPosts(@org.springframework.data.repository.query.Param("ids") java.util.Collection<Long> ids);
    List<Post> findTop100ByRepostOfIdOrderByCreatedAtDesc(Long postId);
    boolean existsByAuthorIdAndRepostOfId(Long authorId, Long postId);
    long countByDeletedAtIsNullAndDraftFalse();
    boolean existsByAuthorIdAndContentIgnoreCaseAndCreatedAtAfterAndDeletedAtIsNull(Long authorId, String content, java.time.LocalDateTime after);
}
