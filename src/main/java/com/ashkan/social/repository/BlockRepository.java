package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface BlockRepository extends JpaRepository<Block,Long>{ Optional<Block> findByBlockerAndBlocked(User blocker,User blocked); boolean existsByBlockerAndBlocked(User blocker,User blocked); }
