package com.ashkan.social.repository;
import com.ashkan.social.model.Follow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface FollowRepository extends JpaRepository<Follow, Long> {
 boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);
 long countByFollowingId(Long id); long countByFollowerId(Long id);
 void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);
 @Query("select f.following.id from Follow f where f.follower.id = :followerId")
 List<Long> findFollowingIds(@Param("followerId") Long followerId);
 @Query("select f.follower.id from Follow f where f.following.id = :followingId")
 List<Long> findFollowerIds(@Param("followingId") Long followingId);
}
