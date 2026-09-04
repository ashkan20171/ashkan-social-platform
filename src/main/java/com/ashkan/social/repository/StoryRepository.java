package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.*; import java.time.*; import java.util.*;
public interface StoryRepository extends JpaRepository<Story,Long>{List<Story> findTop50ByExpiresAtAfterOrderByCreatedAtDesc(Instant now);}
