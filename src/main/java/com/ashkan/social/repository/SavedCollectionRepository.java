package com.ashkan.social.repository;

import com.ashkan.social.model.SavedCollection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SavedCollectionRepository extends JpaRepository<SavedCollection, Long> {
    List<SavedCollection> findByOwnerIdOrderByUpdatedAtDesc(Long ownerId);
    Optional<SavedCollection> findByIdAndOwnerId(Long id, Long ownerId);
    boolean existsByOwnerIdAndNameIgnoreCase(Long ownerId, String name);
    boolean existsByOwnerIdAndNameIgnoreCaseAndIdNot(Long ownerId, String name, Long id);
}
