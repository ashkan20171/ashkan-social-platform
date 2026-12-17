package com.ashkan.social.repository;

import com.ashkan.social.model.CommunityJoinRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CommunityJoinRequestRepository extends JpaRepository<CommunityJoinRequest, Long> {
    Optional<CommunityJoinRequest> findByGroupIdAndUserId(Long groupId, Long userId);
    List<CommunityJoinRequest> findByGroupIdAndStatusOrderByCreatedAtAsc(Long groupId, String status);
    boolean existsByGroupIdAndUserIdAndStatus(Long groupId, Long userId, String status);
}
