package com.ashkan.social.repository;

import com.ashkan.social.model.GroupMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GroupMessageRepository extends JpaRepository<GroupMessage, Long> {
    List<GroupMessage> findTop100ByGroupIdOrderBySentAtAsc(Long groupId);
    Optional<GroupMessage> findByIdAndGroupId(Long id, Long groupId);
}
