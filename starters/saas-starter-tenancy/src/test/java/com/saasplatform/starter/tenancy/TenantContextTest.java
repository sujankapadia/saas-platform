package com.saasplatform.starter.tenancy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TenantContextTest {

    @AfterEach
    void cleanup() {
        TenantContext.clear();
    }

    @Test
    void shouldSetAndGetTenantId() {
        TenantContext.setTenantId("tenant-1");
        assertThat(TenantContext.getTenantId()).isEqualTo("tenant-1");
    }

    @Test
    void shouldReturnNullWhenNotSet() {
        assertThat(TenantContext.getTenantId()).isNull();
    }

    @Test
    void shouldClearTenantId() {
        TenantContext.setTenantId("tenant-1");
        TenantContext.clear();
        assertThat(TenantContext.getTenantId()).isNull();
    }

    @Test
    void requireShouldThrowWhenNotSet() {
        assertThatThrownBy(TenantContext::require)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("No tenant ID");
    }

    @Test
    void requireShouldReturnTenantIdWhenSet() {
        TenantContext.setTenantId("tenant-1");
        assertThat(TenantContext.require()).isEqualTo("tenant-1");
    }
}
