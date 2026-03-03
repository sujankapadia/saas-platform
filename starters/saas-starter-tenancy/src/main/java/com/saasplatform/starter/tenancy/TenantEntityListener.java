package com.saasplatform.starter.tenancy;

import jakarta.persistence.PrePersist;
import java.time.Instant;

public class TenantEntityListener {

    @PrePersist
    public void setTenantOnCreate(Object entity) {
        if (entity instanceof BaseTenantEntity base) {
            Instant now = Instant.now();
            if (base.getTenantId() == null) {
                base.setTenantId(TenantContext.require());
            }
            if (base.getCreatedAt() == null) {
                base.setCreatedAt(now);
            }
            if (base.getUpdatedAt() == null) {
                base.setUpdatedAt(now);
            }
        }
    }
}
