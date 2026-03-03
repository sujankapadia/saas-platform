package com.saasplatform.starter.tenancy;

public interface TenantAware {
    String getTenantId();
    void setTenantId(String tenantId);
}
