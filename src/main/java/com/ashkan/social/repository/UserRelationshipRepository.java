package com.ashkan.social.repository;

import com.ashkan.social.model.UserRelationship;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRelationshipRepository extends JpaRepository<UserRelationship, Long> {
    Optional<UserRelationship> findByOwnerIdAndTargetIdAndType(Long ownerId, Long targetId, String type);
    boolean existsByOwnerIdAndTargetIdAndType(Long ownerId, Long targetId, String type);
    List<UserRelationship> findByOwnerIdAndTypeOrderByCreatedAtDesc(Long ownerId, String type);
    void deleteByOwnerIdAndTargetIdAndType(Long ownerId, Long targetId, String type);
}
