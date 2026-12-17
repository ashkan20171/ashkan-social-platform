package com.ashkan.social.repository;

import com.ashkan.social.model.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface StoryRepository extends JpaRepository<Story, Long> {
    List<Story> findAllByExpiresAtAfterOrderByCreatedAtDesc(LocalDateTime now);
    Optional<Story> findByIdAndAuthorId(Long id, Long authorId);
    long countByExpiresAtAfter(LocalDateTime now);
    long deleteByExpiresAtBefore(LocalDateTime cutoff);
    List<Story> findAllByAuthorIdOrderByCreatedAtDesc(Long authorId);
    List<Story> findAllByAuthorIdAndHighlightedTrueOrderByCreatedAtDesc(Long authorId);
}
