package com.ashkan.social.repository;

import com.ashkan.social.model.PollVote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PollVoteRepository extends JpaRepository<PollVote, Long> {
    Optional<PollVote> findByPollIdAndUserId(Long pollId, Long userId);
    List<PollVote> findByPollId(Long pollId);
    long countByPollIdAndOptionIndex(Long pollId, int optionIndex);
    boolean existsByPollIdAndUserId(Long pollId, Long userId);
}
