package com.saasplatform.starter.tenancy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TenantEntityListenerTest {

    private final TenantEntityListener listener = new TenantEntityListener();

    @AfterEach
    void cleanup() {
        TenantContext.clear();
    }

    @Test
    void shouldSetTenantIdAndTimestampsOnPrePersist() {
        TenantContext.setTenantId("tenant-1");

        var entity = new TestEntity();
        listener.setTenantOnCreate(entity);

        assertThat(entity.getTenantId()).isEqualTo("tenant-1");
        assertThat(entity.getCreatedAt()).isNotNull();
        assertThat(entity.getUpdatedAt()).isNotNull();
    }

    @Test
    void shouldNotOverrideExistingTenantId() {
        TenantContext.setTenantId("tenant-2");

        var entity = new TestEntity();
        entity.setTenantId("tenant-1");
        listener.setTenantOnCreate(entity);

        assertThat(entity.getTenantId()).isEqualTo("tenant-1");
    }

    @Test
    void shouldThrowWhenNoTenantContextSet() {
        var entity = new TestEntity();
        assertThatThrownBy(() -> listener.setTenantOnCreate(entity))
                .isInstanceOf(IllegalStateException.class);
    }

    // Concrete subclass for testing
    static class TestEntity extends BaseTenantEntity {
    }
}
