package com.example.feedback.repository;

import com.example.feedback.domain.FeedbackItem;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FeedbackItemRepository extends JpaRepository<FeedbackItem, UUID> {

    List<FeedbackItem> findByTenantId(String tenantId);

    Optional<FeedbackItem> findByIdAndTenantId(UUID id, String tenantId);
}
