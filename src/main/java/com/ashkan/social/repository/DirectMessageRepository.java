package com.ashkan.social.repository;

import com.ashkan.social.model.DirectMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DirectMessageRepository extends JpaRepository<DirectMessage, Long> {
    List<DirectMessage> findBySenderIdAndRecipientIdOrSenderIdAndRecipientIdOrderBySentAtAsc(
            Long senderA, Long recipientA, Long senderB, Long recipientB);
    List<DirectMessage> findTop100BySenderIdOrRecipientIdOrderBySentAtDesc(Long senderId, Long recipientId);
    @Modifying
    @Query("update DirectMessage m set m.readAt = CURRENT_TIMESTAMP where m.sender.id = :senderId and m.recipient.id = :recipientId and m.readAt is null")
    int markConversationRead(@Param("senderId") Long senderId, @Param("recipientId") Long recipientId);
}
