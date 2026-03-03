package com.example.feedback.service;

import com.example.feedback.domain.FeedbackItem;
import com.example.feedback.repository.FeedbackItemRepository;
import com.saasplatform.starter.tenancy.TenantContext;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FeedbackService {

    private final FeedbackItemRepository repository;

    public FeedbackService(FeedbackItemRepository repository) {
        this.repository = repository;
    }

    public FeedbackItem create(FeedbackItem item) {
        return repository.save(item);
    }

    @Transactional(readOnly = true)
    public List<FeedbackItem> listForCurrentTenant() {
        return repository.findByTenantId(TenantContext.require());
    }

    @Transactional(readOnly = true)
    public FeedbackItem getById(UUID id) {
        return repository.findByIdAndTenantId(id, TenantContext.require())
                .orElseThrow(() -> new RuntimeException("Feedback item not found: " + id));
    }
}
