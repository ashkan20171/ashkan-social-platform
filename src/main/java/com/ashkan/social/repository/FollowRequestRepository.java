package com.ashkan.social.repository;

import com.ashkan.social.model.FollowRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FollowRequestRepository extends JpaRepository<FollowRequest, Long> {
    Optional<FollowRequest> findByRequesterIdAndTargetId(Long requesterId, Long targetId);
    List<FollowRequest> findByTargetIdAndStatusOrderByCreatedAtDesc(Long targetId, String status);
    List<FollowRequest> findByRequesterIdAndStatusOrderByCreatedAtDesc(Long requesterId, String status);
    boolean existsByRequesterIdAndTargetIdAndStatus(Long requesterId, Long targetId, String status);
}
