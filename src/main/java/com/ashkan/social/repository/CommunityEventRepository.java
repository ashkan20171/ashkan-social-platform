package com.ashkan.social.repository;

import com.ashkan.social.model.CommunityEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CommunityEventRepository extends JpaRepository<CommunityEvent, Long> {
    List<CommunityEvent> findTop100ByGroupIdOrderByStartsAtAsc(Long groupId);
    Optional<CommunityEvent> findByIdAndGroupId(Long id, Long groupId);
}
