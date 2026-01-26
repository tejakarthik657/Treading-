package com.tradingplatform.model.enums;

public enum OrderType {
    MARKET("MARKET", "Market Order - Buy/Sell at current price"),
    LIMIT("LIMIT", "Limit Order - Buy/Sell at specified price"),
    STOP("STOP", "Stop Order - Trigger at specified price"),
    STOP_LIMIT("STOP_LIMIT", "Stop Limit - Combine stop and limit"),
    TRAILING_STOP("TRAILING_STOP", "Trailing Stop - Move with price");

    private final String code;
    private final String description;

    OrderType(String code, String description) {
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
