package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface FollowRequestRepository extends JpaRepository<FollowRequest,Long>{ Optional<FollowRequest> findByRequesterAndTarget(User r,User t); List<FollowRequest> findByTargetAndStatusOrderByCreatedAtDesc(User t,String status); }
