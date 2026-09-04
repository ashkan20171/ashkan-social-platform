package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface NotificationRepository extends JpaRepository<Notification,Long>{List<Notification> findTop30ByRecipientOrderByCreatedAtDesc(User user); long countByRecipientAndReadFlagFalse(User user); List<Notification> findByRecipientAndReadFlagFalse(User user);}
