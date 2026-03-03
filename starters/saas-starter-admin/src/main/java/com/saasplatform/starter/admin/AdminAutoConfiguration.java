package com.saasplatform.starter.admin;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@AutoConfiguration
@EnableConfigurationProperties(AdminProperties.class)
@ConditionalOnProperty(prefix = "saas.admin", name = "enabled", havingValue = "true", matchIfMissing = true)
public class AdminAutoConfiguration {
}
