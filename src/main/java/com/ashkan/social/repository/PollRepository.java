package com.ashkan.social.repository;

import com.ashkan.social.model.Poll;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PollRepository extends JpaRepository<Poll, Long> {
    List<Poll> findTop100ByVisibilityOrCreatorIdOrderByCreatedAtDesc(String visibility, Long creatorId);
    List<Poll> findTop100ByVisibilityOrderByCreatedAtDesc(String visibility);
    List<Poll> findTop100ByGroupIdOrderByCreatedAtDesc(Long groupId);
}
