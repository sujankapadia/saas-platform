package com.saasplatform.starter.tenancy;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TenantFilterTest {

    private final TenantFilter filter = new TenantFilter();

    @Test
    void shouldExtractTenantFromHeader() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("X-Tenant-ID", "tenant-1");
        var response = new MockHttpServletResponse();
        var chain = new MockFilterChain();

        // Capture tenant ID during filter chain execution
        var capturedTenant = new String[1];
        var capturingChain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req,
                                 jakarta.servlet.ServletResponse res) {
                capturedTenant[0] = TenantContext.getTenantId();
            }
        };

        filter.doFilterInternal(request, response, capturingChain);

        assertThat(capturedTenant[0]).isEqualTo("tenant-1");
        // Should be cleared after filter completes
        assertThat(TenantContext.getTenantId()).isNull();
    }

    @Test
    void shouldNotOverrideExistingTenantContext() throws Exception {
        TenantContext.setTenantId("jwt-tenant");

        var request = new MockHttpServletRequest();
        request.addHeader("X-Tenant-ID", "header-tenant");
        var response = new MockHttpServletResponse();

        var capturedTenant = new String[1];
        var capturingChain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req,
                                 jakarta.servlet.ServletResponse res) {
                capturedTenant[0] = TenantContext.getTenantId();
            }
        };

        filter.doFilterInternal(request, response, capturingChain);

        // JWT-set tenant should not be overridden
        assertThat(capturedTenant[0]).isEqualTo("jwt-tenant");
    }

    @Test
    void shouldHandleMissingHeader() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();

        var capturedTenant = new String[1];
        var capturingChain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req,
                                 jakarta.servlet.ServletResponse res) {
                capturedTenant[0] = TenantContext.getTenantId();
            }
        };

        filter.doFilterInternal(request, response, capturingChain);

        assertThat(capturedTenant[0]).isNull();
    }
}
