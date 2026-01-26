package com.tradingplatform.model.enums;

public enum CompanySector {
    TECHNOLOGY("TECHNOLOGY", "Tech Companies"),
    FINANCE("FINANCE", "Financial Services"),
    HEALTHCARE("HEALTHCARE", "Healthcare & Pharma"),
    ENERGY("ENERGY", "Energy & Utilities"),
    CONSUMER("CONSUMER", "Consumer Goods & Retail"),
    INDUSTRIAL("INDUSTRIAL", "Industrial & Manufacturing"),
    REAL_ESTATE("REAL_ESTATE", "Real Estate & Construction"),
    TELECOM("TELECOM", "Telecommunications"),
    MATERIALS("MATERIALS", "Basic Materials & Mining"),
    UTILITIES("UTILITIES", "Utilities");

    private final String code;
    private final String description;

    CompanySector(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
