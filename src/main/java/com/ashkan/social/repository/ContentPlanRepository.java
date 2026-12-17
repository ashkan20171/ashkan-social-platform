package com.ashkan.social.repository;

import com.ashkan.social.model.ContentPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface ContentPlanRepository extends JpaRepository<ContentPlan, Long> {
    List<ContentPlan> findByOwnerIdOrderByUpdatedAtDesc(Long ownerId);
    List<ContentPlan> findTop100ByStatusAndScheduledAtLessThanEqualOrderByScheduledAtAsc(ContentPlan.Status status, LocalDateTime now);
}
