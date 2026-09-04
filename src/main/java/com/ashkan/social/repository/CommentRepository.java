package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface CommentRepository extends JpaRepository<Comment,Long>{List<Comment> findByPostOrderByCreatedAtAsc(Post post);}
