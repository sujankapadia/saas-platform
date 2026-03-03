package com.saasplatform.starter.tenancy;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(TenancyProperties.class)
@ConditionalOnProperty(prefix = "saas.tenancy", name = "enabled", havingValue = "true", matchIfMissing = true)
public class TenancyAutoConfiguration {

    @Bean
    public TenantFilter tenantFilter() {
        return new TenantFilter();
    }

    @Bean
    public TenantEntityListener tenantEntityListener() {
        return new TenantEntityListener();
    }
}
