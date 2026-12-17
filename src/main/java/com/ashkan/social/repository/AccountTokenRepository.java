package com.ashkan.social.repository;
import com.ashkan.social.model.AccountToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface AccountTokenRepository extends JpaRepository<AccountToken,Long>{
 Optional<AccountToken> findByTokenHashAndPurpose(String tokenHash,String purpose);
 void deleteByUserIdAndPurpose(Long userId,String purpose);
}
