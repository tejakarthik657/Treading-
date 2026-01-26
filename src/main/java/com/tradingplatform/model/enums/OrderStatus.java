package com.tradingplatform.model.enums;

public enum OrderStatus {
    PENDING("PENDING", "Order pending execution"),
    OPEN("OPEN", "Order open in market"),
    PARTIALLY_FILLED("PARTIALLY_FILLED", "Order partially filled"),
    FILLED("FILLED", "Order completely filled"),
    CANCELLED("CANCELLED", "Order cancelled"),
    REJECTED("REJECTED", "Order rejected"),
    EXPIRED("EXPIRED", "Order expired");

    private final String code;
    private final String description;

    OrderStatus(String code, String description) {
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
