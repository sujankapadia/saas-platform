package com.saasplatform.starter.billing;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@AutoConfiguration
@EnableConfigurationProperties(BillingProperties.class)
@ConditionalOnProperty(prefix = "saas.billing", name = "enabled", havingValue = "true", matchIfMissing = true)
public class BillingAutoConfiguration {
}
