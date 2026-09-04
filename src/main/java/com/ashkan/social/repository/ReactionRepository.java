package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ReactionRepository extends JpaRepository<Reaction,Long>{ Optional<Reaction> findByPostAndUser(Post p,User u); long countByPostAndType(Post p,String type); }
