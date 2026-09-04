package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface BookmarkRepository extends JpaRepository<Bookmark,Long>{Optional<Bookmark> findByUserAndPost(User u,Post p); List<Bookmark> findTop50ByUserOrderByCreatedAtDesc(User u);}
