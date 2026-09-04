package com.ashkan.social.repository;
import com.ashkan.social.domain.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface MessageRepository extends JpaRepository<Message,Long>{List<Message> findTop100BySenderAndRecipientOrSenderAndRecipientOrderByCreatedAtAsc(User a,User b,User c,User d); long countByRecipientAndReadFlagFalse(User u);}
