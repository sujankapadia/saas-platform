package com.saasplatform.starter.observability;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "saas.observability")
public class ObservabilityProperties {

    private boolean enabled = true;
    private boolean jsonLogging = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isJsonLogging() {
        return jsonLogging;
    }

    public void setJsonLogging(boolean jsonLogging) {
        this.jsonLogging = jsonLogging;
    }
}
