package com.simats.radisafe.api;

public class SSOLoginRequest {
    private String domain;

    public SSOLoginRequest(String domain) {
        this.domain = domain;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }
}
