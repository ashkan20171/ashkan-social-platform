
package com.ashkan.social.repository;
import com.ashkan.social.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime; import java.util.List; import java.util.Optional;
public interface UserSessionRepository extends JpaRepository<UserSession,Long>{
 Optional<UserSession> findBySessionIdHash(String hash);
 Optional<UserSession> findBySessionIdHashAndRevokedAtIsNullAndExpiresAtAfter(String hash,LocalDateTime now);
 List<UserSession> findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByLastSeenAtDesc(Long userId,LocalDateTime now);
}
