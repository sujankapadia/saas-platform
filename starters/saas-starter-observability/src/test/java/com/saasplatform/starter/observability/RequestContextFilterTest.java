package com.saasplatform.starter.observability;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestContextFilterTest {

    private final RequestContextFilter filter = new RequestContextFilter();

    @Test
    void shouldGenerateRequestIdWhenNotProvided() throws Exception {
        var request = new MockHttpServletRequest();
        var response = new MockHttpServletResponse();

        var capturedRequestId = new String[1];
        var chain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req,
                                 jakarta.servlet.ServletResponse res) {
                capturedRequestId[0] = MDC.get("requestId");
            }
        };

        filter.doFilterInternal(request, response, chain);

        assertThat(capturedRequestId[0]).isNotNull().isNotBlank();
        assertThat(response.getHeader("X-Request-ID")).isEqualTo(capturedRequestId[0]);
        // MDC should be cleaned up
        assertThat(MDC.get("requestId")).isNull();
    }

    @Test
    void shouldUseProvidedRequestId() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("X-Request-ID", "custom-id-123");
        var response = new MockHttpServletResponse();

        var capturedRequestId = new String[1];
        var chain = new MockFilterChain() {
            @Override
            public void doFilter(jakarta.servlet.ServletRequest req,
                                 jakarta.servlet.ServletResponse res) {
                capturedRequestId[0] = MDC.get("requestId");
            }
        };

        filter.doFilterInternal(request, response, chain);

        assertThat(capturedRequestId[0]).isEqualTo("custom-id-123");
        assertThat(response.getHeader("X-Request-ID")).isEqualTo("custom-id-123");
    }
}
