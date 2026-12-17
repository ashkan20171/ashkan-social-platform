package com.ashkan.social.repository;

import com.ashkan.social.model.UserRewardEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;

public interface UserRewardEventRepository extends JpaRepository<UserRewardEvent, Long> {
    boolean existsByUserIdAndEventKey(Long userId, String eventKey);
    long countByUserIdAndEventKeyStartingWith(Long userId, String prefix);
    @Query("select count(e) from UserRewardEvent e where e.user.id = :userId and e.eventKey like concat(:prefix, '%') and e.createdAt >= :since")
    long countSince(@Param("userId") Long userId, @Param("prefix") String prefix, @Param("since") LocalDateTime since);
    @Query("select coalesce(sum(e.points), 0) from UserRewardEvent e where e.user.id = :userId and e.createdAt >= :since")
    long sumPointsSince(@Param("userId") Long userId, @Param("since") LocalDateTime since);
}
