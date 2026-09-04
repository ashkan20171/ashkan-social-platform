package com.ashkan.social.repository;
import com.ashkan.social.domain.User; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface UserRepository extends JpaRepository<User,Long>{Optional<User> findByUsername(String username); Optional<User> findByEmail(String email); List<User> findTop10ByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(String a,String b);}
