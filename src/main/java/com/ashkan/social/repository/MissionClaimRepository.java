package com.ashkan.social.repository;
import com.ashkan.social.model.MissionClaim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;
public interface MissionClaimRepository extends JpaRepository<MissionClaim,Long>{
 boolean existsByUserIdAndMissionCodeAndPeriodKey(Long userId,String missionCode,String periodKey);
 List<MissionClaim> findByUserIdAndMissionCodeStartingWithOrderByClaimedAtDesc(Long userId,String prefix);
 long countByUserIdAndMissionCodeStartingWithAndClaimedAtGreaterThanEqual(Long userId,String prefix,LocalDateTime since);
}
