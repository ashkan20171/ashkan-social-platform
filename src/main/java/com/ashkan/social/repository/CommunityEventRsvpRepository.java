package com.ashkan.social.repository;
import com.ashkan.social.model.CommunityEventRsvp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface CommunityEventRsvpRepository extends JpaRepository<CommunityEventRsvp,Long> {
    Optional<CommunityEventRsvp> findByEventIdAndUserId(Long eventId, Long userId);
    List<CommunityEventRsvp> findByEventId(Long eventId);
    long countByEventIdAndStatus(Long eventId, String status);
}
