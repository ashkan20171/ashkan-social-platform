package com.ashkan.social.repository;
import com.ashkan.social.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<AppUser, Long> {
 Optional<AppUser> findByUsername(String username);
 Optional<AppUser> findByUsernameIgnoreCase(String username);
 Optional<AppUser> findByEmailIgnoreCase(String email);
 @org.springframework.data.jpa.repository.Query("select u from AppUser u where lower(u.username) like lower(concat('%', :q, '%')) or lower(coalesce(u.displayName, '')) like lower(concat('%', :q, '%')) or lower(coalesce(u.bio, '')) like lower(concat('%', :q, '%')) order by u.createdAt desc")
 java.util.List<AppUser> search(@org.springframework.data.repository.query.Param("q") String q);
 java.util.List<AppUser> findAllByOrderByCreatedAtDesc();
 java.util.List<AppUser> findAllByEnabledTrue();
 java.util.List<AppUser> findTop50ByEnabledTrueOrderByPointsDescCreatedAtAsc();
 long countByRoleAndEnabledTrue(String role);
 boolean existsByUsername(String username);
 boolean existsByEmail(String email);
}
