package com.tradingplatform.model.enums;

public enum UserRole {
    ADMIN("ADMIN", "Administrator"),
    USER("USER", "Regular User"),
    PREMIUM("PREMIUM", "Premium User"),
    TRADER("TRADER", "Professional Trader");

    private final String code;
    private final String description;

    UserRole(String code, String description) {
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
