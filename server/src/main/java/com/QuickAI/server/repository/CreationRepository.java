package com.QuickAI.server.repository;

import com.QuickAI.server.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreationRepository extends JpaRepository<Creation, Long> {

    // Equivalent to: SELECT * FROM creations WHERE user_id = ? ORDER BY created_at DESC
    List<Creation> findByUserIdOrderByCreatedAtDesc(String userId);

    // Equivalent to: SELECT * FROM creations WHERE publish = true ORDER BY created_at DESC
    List<Creation> findByPublishTrueOrderByCreatedAtDesc();

    // Used for the credit limit check (replaces the need to sync counters with Clerk)
    // Equivalent to: SELECT COUNT(*) FROM creations WHERE user_id = ?
    long countByUserId(String userId);
}