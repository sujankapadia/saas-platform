package com.saasplatform.starter.email;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@AutoConfiguration
@EnableConfigurationProperties(EmailProperties.class)
@ConditionalOnProperty(prefix = "saas.email", name = "enabled", havingValue = "true", matchIfMissing = true)
public class EmailAutoConfiguration {
}
