package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.domain.Pageable; import java.util.*;
public interface PostRepository extends JpaRepository<Post,Long>{List<Post> findTop50ByOrderByCreatedAtDesc(); List<Post> findTop50ByAuthorOrderByCreatedAtDesc(User author); List<Post> findAllByOrderByCreatedAtDesc(Pageable pageable);}
